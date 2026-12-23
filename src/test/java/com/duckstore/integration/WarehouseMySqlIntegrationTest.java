package com.duckstore.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.store.service.OrderPricingService;
import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.DuckResponse;
import com.duckstore.warehouse.dto.UpdateDuckRequest;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;
import com.duckstore.warehouse.service.DuckService;

// Opt-in real MySQL tests. Never point cleanup at the normal warehouse database.
@EnabledIfEnvironmentVariable(named = "DUCKSTORE_MYSQL_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:mysql://localhost:3306/duck_store_test",
        "spring.datasource.username=${TEST_DB_USERNAME:root}",
        "spring.datasource.password=${TEST_DB_PASSWORD}",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=validate"
})
class WarehouseMySqlIntegrationTest {

    @Autowired private DuckService warehouse;
    @Autowired private OrderPricingService pricing;
    @Autowired private JdbcTemplate jdbc;
    @LocalServerPort private int port;

    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1).connectTimeout(Duration.ofSeconds(10)).build();

    @BeforeEach
    void setUp() {
        clearDedicatedTestDatabase();
    }

    @AfterEach
    void tearDown() {
        clearDedicatedTestDatabase();
    }

    private void clearDedicatedTestDatabase() {
        assertEquals("duck_store_test", jdbc.queryForObject("SELECT DATABASE()", String.class));
        jdbc.update("DELETE FROM ducks");
    }

    @Test
    void addMergesQuantityButEditReplacesQuantity() {
        DuckResponse first = add("100.00", 100);
        DuckResponse merged = add("100.00", 200);

        assertEquals(first.id(), merged.id());
        assertEquals(300, merged.quantity());
        assertEquals(1, activeCount());
        assertEquals(300, stock(first.id()));

        warehouse.updateDuck(first.id(), new UpdateDuckRequest(money("100.00"), 200));
        assertEquals(200, stock(first.id()));
        assertEquals(1, activeCount());
    }

    @Test
    void listSortsActiveRowsByQuantityInBothDirections() {
        DuckResponse first = add("100.00", 100);
        DuckResponse second = add("120.00", 300);
        DuckResponse third = add("150.00", 200);
        warehouse.deleteDuck(first.id());

        assertEquals(List.of(third.id(), second.id()),
                warehouse.getAllDucks("asc").stream().map(DuckResponse::id).toList());
        assertEquals(List.of(second.id(), third.id()),
                warehouse.getAllDucks("desc").stream().map(DuckResponse::id).toList());
    }

    @Test
    void duplicateEditRollsBackWithoutChangingEitherRecord() {
        DuckResponse first = add("100.00", 50);
        DuckResponse second = add("120.00", 250);

        var error = assertThrows(ResponseStatusException.class,
                () -> warehouse.updateDuck(second.id(), new UpdateDuckRequest(money("100.00"), 999)));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertEquals(2, activeCount());
        assertEquals(50, stock(first.id()));
        assertEquals(250, stock(second.id()));
        assertEquals(money("120.00"), jdbc.queryForObject(
                "SELECT price FROM ducks WHERE id = ?", BigDecimal.class, second.id()));
    }

    @Test
    void deletedRowIsRetainedExcludedAndNotResurrectedByReAdd() {
        DuckResponse old = add("100.00", 50);

        warehouse.deleteDuck(old.id());

        assertEquals(1, jdbc.queryForObject(
                "SELECT COUNT(*) FROM ducks WHERE id = ? AND deleted = TRUE", Integer.class, old.id()));
        assertTrue(warehouse.getAllDucks("desc").isEmpty());
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> quote(1)).getStatusCode());

        DuckResponse replacement = add("100.00", 20);

        assertNotEquals(old.id(), replacement.id());
        assertEquals(20, replacement.quantity());
        assertEquals(1, activeCount());
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM ducks", Integer.class));
        assertEquals(50, stock(old.id()));
    }

    @Test
    void selectsLowestEligiblePriceWithoutCombiningLotsOrReducingStock() {
        DuckResponse cheap = add("100.00", 50);
        DuckResponse middle = add("120.00", 250);
        DuckResponse expensive = add("150.00", 500);

        assertEquals(money("100.00"), quote(50).unitPrice());
        assertEquals(money("120.00"), quote(150).unitPrice());
        assertEquals(money("150.00"), quote(300).unitPrice());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> quote(600)).getStatusCode());

        assertEquals(50, stock(cheap.id()));
        assertEquals(250, stock(middle.id()));
        assertEquals(500, stock(expensive.id()));

        warehouse.deleteDuck(cheap.id());
        assertEquals(money("120.00"), quote(50).unitPrice());
    }

    @ParameterizedTest(name = "existing inventory: {0}")
    @ValueSource(booleans = {false, true})
    void simultaneousHttpAddsPreserveSingleActiveRecordAndEveryUnit(boolean existing) throws Exception {
        Integer originalId = existing ? add("100.00", 250).id() : null;
        int requestCount = 10;
        CountDownLatch ready = new CountDownLatch(requestCount);
        CountDownLatch start = new CountDownLatch(1);
        var executor = Executors.newFixedThreadPool(requestCount);
        List<Future<HttpResponse<String>>> responses = new ArrayList<>();

        try {
            for (int i = 0; i < requestCount; i++) {
                responses.add(executor.submit(() -> {
                    ready.countDown();
                    if (!start.await(15, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting for simultaneous start");
                    }
                    return post("/api/ducks", """
                            {"color":"Red","size":"XLarge","price":100.00,"quantity":100}
                            """);
                }));
            }

            assertTrue(ready.await(15, TimeUnit.SECONDS), "All workers must reach the start gate");
            start.countDown();

            for (var response : responses) {
                var result = response.get(45, TimeUnit.SECONDS);
                assertEquals(200, result.statusCode(), result.body());
            }

            assertEquals(1, activeCount());
            var active = warehouse.getAllDucks("desc").getFirst();
            assertEquals(existing ? 1250 : 1000, active.quantity());
            if (existing) {
                assertEquals(originalId, active.id());
            }
        } finally {
            start.countDown();
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(45, TimeUnit.SECONDS), "Concurrent workers must terminate");
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"color\":\"Red\",\"size\":\"XLarge\",\"quantity\":10.5,\"country\":\"India\",\"shippingMode\":\"AIR\"}",
            "{\"color\":\"Red\",\"size\":\"XLarge\",\"quantity\":10,\"country\":\"India\",\"shippingMode\":0}",
            "{\"color\":\"Blue\",\"size\":\"XLarge\",\"quantity\":10,\"country\":\"India\",\"shippingMode\":\"AIR\"}",
            "{\"color\":\"Red\",\"size\":\"XLarge\",\"quantity\":0,\"country\":\"\",\"shippingMode\":\"AIR\"}"
    })
    void rejectsInvalidOrderJsonWithStructuredBadRequest(String body) throws Exception {
        var response = post("/api/orders/pricing", body);

        assertEquals(400, response.statusCode(), response.body());
        assertTrue(response.body().contains("\"message\""), response.body());
        assertTrue(response.body().contains("\"fieldErrors\""), response.body());
    }

    @Test
    void rejectsInvalidAddWithoutCreatingRow() throws Exception {
        var response = post("/api/ducks", """
                {"color":"Red","size":"XLarge","price":0,"quantity":-1}
                """);

        assertEquals(400, response.statusCode(), response.body());
        assertTrue(response.body().contains("\"price\""));
        assertTrue(response.body().contains("\"quantity\""));
        assertEquals(0, activeCount());
    }

    private DuckResponse add(String price, int quantity) {
        return warehouse.addDuck(new AddDuckRequest(DuckColor.Red, DuckSize.XLarge, money(price), quantity));
    }

    private OrderPricingResponse quote(int quantity) {
        return pricing.calculateOrderPrice(
                new OrderPricingRequest(DuckColor.Red, DuckSize.XLarge, quantity, "India", ShippingMode.AIR));
    }

    private int activeCount() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM ducks WHERE deleted = FALSE", Integer.class);
    }

    private int stock(Integer id) {
        return jdbc.queryForObject("SELECT quantity FROM ducks WHERE id = ?", Integer.class, id);
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(35))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private BigDecimal money(String value) {
        return new BigDecimal(value);
    }
}
