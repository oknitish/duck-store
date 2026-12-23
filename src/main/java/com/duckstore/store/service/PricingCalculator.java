package com.duckstore.store.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.enums.PackagingType;
import com.duckstore.store.enums.ProtectionMaterial;
import com.duckstore.store.enums.ShippingMode;
import com.duckstore.warehouse.enums.DuckSize;

@Component
public class PricingCalculator {

	private static final int BULK_DISCOUNT_THRESHOLD = 100;
	private static final int AIR_DISCOUNT_THRESHOLD = 1000;

	private static final BigDecimal BULK_DISCOUNT_RATE = new BigDecimal("0.20");
	private static final BigDecimal AIR_DISCOUNT_RATE = new BigDecimal("0.15");

	private static final BigDecimal SEA_SHIPPING_CHARGE = new BigDecimal("400.00");
	private static final BigDecimal LAND_SHIPPING_RATE = new BigDecimal("10.00");
	private static final BigDecimal AIR_SHIPPING_RATE = new BigDecimal("30.00");

	public OrderPricingResponse calculate(OrderPricingRequest request, BigDecimal unitPrice) {

		int quantity = request.quantity();
		String country = request.country().strip();

		BigDecimal basePrice = round(unitPrice.multiply(BigDecimal.valueOf(quantity)));

		BigDecimal bulkDiscount = calculateBulkDiscount(basePrice, quantity);

		PackagingType packagingType = determinePackaging(request.size());

		BigDecimal packagingAdjustment = round(basePrice.multiply(packagingType.getAdjustmentRate()));

		List<String> protectionMaterials = determineProtection(packagingType, request.shippingMode()).stream()
				.map(ProtectionMaterial::getLabel).toList();

		BigDecimal countryCharge = round(basePrice.multiply(getCountryRate(country)));

		BigDecimal shippingCharge = calculateShipping(request.shippingMode(), quantity);

		BigDecimal shippingDiscount = calculateShippingDiscount(request.shippingMode(), quantity, shippingCharge);

		BigDecimal totalPrice = round(basePrice.subtract(bulkDiscount).add(packagingAdjustment).add(countryCharge)
				.add(shippingCharge).subtract(shippingDiscount));

		return new OrderPricingResponse(request.color(), request.size(), quantity, round(unitPrice), basePrice,
				bulkDiscount, packagingType.getLabel(), packagingAdjustment, protectionMaterials, country,
				countryCharge, request.shippingMode(), shippingCharge, shippingDiscount, totalPrice, "USD");
	}

	private BigDecimal calculateBulkDiscount(BigDecimal basePrice, int quantity) {
		return quantity > BULK_DISCOUNT_THRESHOLD ? round(basePrice.multiply(BULK_DISCOUNT_RATE))
				: round(BigDecimal.ZERO);
	}

	private PackagingType determinePackaging(DuckSize size) {
		return switch (size) {
		case XLarge, Large -> PackagingType.WOODEN_BOX;
		case Medium -> PackagingType.CARDBOARD_BOX;
		case Small, XSmall -> PackagingType.PLASTIC_CONTAINER;
		};
	}

	private List<ProtectionMaterial> determineProtection(PackagingType packagingType, ShippingMode shippingMode) {

		return switch (shippingMode) {
		case AIR -> packagingType == PackagingType.PLASTIC_CONTAINER ? List.of(ProtectionMaterial.BUBBLE_WRAP)
				: List.of(ProtectionMaterial.POLYSTYRENE);

		case LAND -> List.of(ProtectionMaterial.POLYSTYRENE);

		case SEA -> List.of(ProtectionMaterial.MOISTURE_BEADS, ProtectionMaterial.BUBBLE_WRAP);
		};
	}

	private BigDecimal getCountryRate(String country) {
		return switch (country.toUpperCase(Locale.ROOT)) {
		case "USA" -> new BigDecimal("0.18");
		case "BOLIVIA" -> new BigDecimal("0.13");
		case "INDIA" -> new BigDecimal("0.19");
		default -> new BigDecimal("0.15");
		};
	}

	private BigDecimal calculateShipping(ShippingMode shippingMode, int quantity) {
		return round(switch (shippingMode) {
		case SEA -> SEA_SHIPPING_CHARGE;
		case LAND -> LAND_SHIPPING_RATE.multiply(BigDecimal.valueOf(quantity));
		case AIR -> AIR_SHIPPING_RATE.multiply(BigDecimal.valueOf(quantity));
		});
	}

	private BigDecimal calculateShippingDiscount(ShippingMode shippingMode, int quantity, BigDecimal shippingCharge) {

		return shippingMode == ShippingMode.AIR && quantity > AIR_DISCOUNT_THRESHOLD
				? round(shippingCharge.multiply(AIR_DISCOUNT_RATE))
				: round(BigDecimal.ZERO);
	}

	private BigDecimal round(BigDecimal amount) {
		return amount.setScale(2, RoundingMode.HALF_UP);
	}
}