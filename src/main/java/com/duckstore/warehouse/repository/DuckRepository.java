package com.duckstore.warehouse.repository;

import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DuckRepository extends JpaRepository<Duck, Integer> {

    List<Duck> findAllByDeletedFalseOrderByQuantityDesc();

    List<Duck> findAllByDeletedFalseOrderByQuantityAsc();

    Optional<Duck> findByColorAndSizeAndPriceAndDeletedFalse(
            DuckColor color,
            DuckSize size,
            BigDecimal price
    );

    @Modifying
    @Query(value = """
            INSERT INTO ducks
                (color, size, price, quantity, deleted)
            VALUES
                (:color, :size, :price, :quantity, FALSE)
            ON DUPLICATE KEY UPDATE
                quantity = quantity + :quantity
            """, nativeQuery = true)
    void addOrMergeDuck(
            @Param("color") String color,
            @Param("size") String size,
            @Param("price") BigDecimal price,
            @Param("quantity") int quantity
    );
}