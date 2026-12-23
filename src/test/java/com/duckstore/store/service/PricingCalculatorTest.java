package com.duckstore.store.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.store.packaging.PackagingFactory;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

class PricingCalculatorTest {

    private final PricingCalculator calculator = new PricingCalculator();
    private final PackagingFactory packagingFactory = new PackagingFactory();

    // Independent expected values for every pricing rule, both strict discount boundaries,
    // all destination rates, and cent rounding (including a negative half-cent).
    @ParameterizedTest(name = "{0}, {1} units, {3}, {4}")
    @CsvSource({
        // size, qty, price, country, mode, base, bulk, packaging, country, shipping, air discount, total
        "XLarge, 100, 120.00, India, AIR, 12000.00, 0.00, 600.00, 2280.00, 3000.00, 0.00, 17880.00",
        "XLarge, 101, 120.00, India, AIR, 12120.00, 2424.00, 606.00, 2302.80, 3030.00, 0.00, 15634.80",
        "XLarge, 150, 120.00, India, AIR, 18000.00, 3600.00, 900.00, 3420.00, 4500.00, 0.00, 23220.00",
        "XLarge, 150, 120.00, USA, AIR, 18000.00, 3600.00, 900.00, 3240.00, 4500.00, 0.00, 23040.00",
        "XLarge, 150, 120.00, Bolivia, AIR, 18000.00, 3600.00, 900.00, 2340.00, 4500.00, 0.00, 22140.00",
        "XLarge, 150, 120.00, Germany, AIR, 18000.00, 3600.00, 900.00, 2700.00, 4500.00, 0.00, 22500.00",
        "XLarge, 150, 120.00, India, LAND, 18000.00, 3600.00, 900.00, 3420.00, 1500.00, 0.00, 20220.00",
        "XLarge, 150, 120.00, India, SEA, 18000.00, 3600.00, 900.00, 3420.00, 400.00, 0.00, 19120.00",
        "Medium, 100, 100.00, India, AIR, 10000.00, 0.00, -100.00, 1900.00, 3000.00, 0.00, 14800.00",
        "Small, 100, 100.00, India, AIR, 10000.00, 0.00, 1000.00, 1900.00, 3000.00, 0.00, 15900.00",
        "Medium, 1000, 100.00, India, AIR, 100000.00, 20000.00, -1000.00, 19000.00, 30000.00, 0.00, 128000.00",
        "Medium, 1001, 100.00, India, AIR, 100100.00, 20020.00, -1001.00, 19019.00, 30030.00, 4504.50, 123623.50",
        "Medium, 1001, 100.00, India, LAND, 100100.00, 20020.00, -1001.00, 19019.00, 10010.00, 0.00, 108108.00",
        "Medium, 1001, 100.00, India, SEA, 100100.00, 20020.00, -1001.00, 19019.00, 400.00, 0.00, 98498.00",
        "Small, 3, 0.05, USA, SEA, 0.15, 0.00, 0.02, 0.03, 400.00, 0.00, 400.20",
        "Medium, 1, 0.50, Germany, SEA, 0.50, 0.00, -0.01, 0.08, 400.00, 0.00, 400.57",
        "Large, 1, 100.00, ' india ', LAND, 100.00, 0.00, 5.00, 19.00, 10.00, 0.00, 134.00"
    })
    void calculatesEveryBreakdownComponent(DuckSize size, int quantity, String price, String country,
            ShippingMode mode, String base, String bulk, String packaging, String countryCharge,
            String shipping, String shippingDiscount, String total) {
        OrderPricingRequest request = new OrderPricingRequest(DuckColor.Red, size, quantity, country, mode);
        OrderPricingResponse result = calculator.calculate(request, money(price), packagingFactory.create(size, mode));

        assertAll(
                () -> assertEquals(DuckColor.Red, result.color()),
                () -> assertEquals(size, result.size()),
                () -> assertEquals(quantity, result.quantity()),
                () -> assertEquals(mode, result.shippingMode()),
                () -> assertEquals(country.strip(), result.country()),
                () -> assertEquals(money(price), result.unitPrice()),
                () -> assertEquals(money(base), result.basePrice()),
                () -> assertEquals(money(bulk), result.bulkDiscount()),
                () -> assertEquals(money(packaging), result.packagingAdjustment()),
                () -> assertEquals(money(countryCharge), result.countryCharge()),
                () -> assertEquals(money(shipping), result.shippingCharge()),
                () -> assertEquals(money(shippingDiscount), result.shippingDiscount()),
                () -> assertEquals(money(total), result.totalPrice()),
                () -> assertEquals("USD", result.currency()));
    }

    private BigDecimal money(String value) {
        return new BigDecimal(value);
    }
}
