package com.duckstore.store.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.packaging.Packaging;
import com.duckstore.store.packaging.PackagingFactory;
import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.repository.DuckRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderPricingService {

	private final DuckRepository duckRepository;
	private final PricingCalculator pricingCalculator;
	private final PackagingFactory packagingFactory;

	@Transactional(readOnly = true)
	public OrderPricingResponse calculateOrderPrice(OrderPricingRequest request) {

		log.info("Calculating order price: color={}, size={}, quantity={}, country={}, shipping={}", request.color(),
				request.size(), request.quantity(), request.country(), request.shippingMode());

		Duck duck = duckRepository
				.findFirstByColorAndSizeAndDeletedFalseAndQuantityGreaterThanEqualOrderByPriceAscIdAsc(request.color(),
						request.size(), request.quantity())
				.orElseThrow(() -> handleUnavailableDuck(request));

		Packaging packaging = packagingFactory.create(request.size(), request.shippingMode());
		OrderPricingResponse response = pricingCalculator.calculate(request, duck.getPrice(), packaging);

		log.info("Order pricing calculated: duckId={}, totalPrice={}, currency={}", duck.getId(), response.totalPrice(),
				response.currency());

		return response;
	}

	private ResponseStatusException handleUnavailableDuck(OrderPricingRequest request) {

		boolean exists = duckRepository.existsByColorAndSizeAndDeletedFalse(request.color(), request.size());

		if (exists) {
			return new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient warehouse stock");
		}

		return new ResponseStatusException(HttpStatus.NOT_FOUND, "Requested duck is not available");
	}
}