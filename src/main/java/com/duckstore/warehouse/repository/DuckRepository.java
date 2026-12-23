package com.duckstore.warehouse.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.enums.DuckColor;
import com.duckstore.warehouse.enums.DuckSize;

import jakarta.persistence.LockModeType;


public interface DuckRepository extends JpaRepository<Duck, Integer> {

	List<Duck> findAllByDeletedFalseOrderByQuantityDesc();

	List<Duck> findAllByDeletedFalseOrderByQuantityAsc();

	Optional<Duck> findByColorAndSizeAndPriceAndDeletedFalse(DuckColor color, DuckSize size, BigDecimal price);

	@Modifying
	@Query(value = """
			INSERT INTO ducks
			    (color, size, price, quantity, deleted)
			VALUES
			    (:color, :size, :price, :quantity, FALSE)
			ON DUPLICATE KEY UPDATE
			    quantity = quantity + :quantity
			""", nativeQuery = true)
	void addOrMergeDuck(@Param("color") String color, @Param("size") String size, @Param("price") BigDecimal price,
			@Param("quantity") int quantity);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT d FROM Duck d WHERE d.id = :id AND d.deleted = false")
	
	Optional<Duck> findActiveForUpdate(@Param("id") Integer id);
	Optional<Duck> findFirstByColorAndSizeAndDeletedFalseAndQuantityGreaterThanEqualOrderByPriceAscIdAsc(
	        DuckColor color, DuckSize size, int quantity);

	boolean existsByColorAndSizeAndDeletedFalse(DuckColor color, DuckSize size);
}