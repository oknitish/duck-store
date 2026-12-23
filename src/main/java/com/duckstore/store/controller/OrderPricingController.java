package com.duckstore.store.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.duckstore.store.dto.OrderPricingRequest;
import com.duckstore.store.dto.OrderPricingResponse;
import com.duckstore.store.service.OrderPricingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderPricingController {

	private final OrderPricingService orderPricingService;

	@PostMapping("/pricing")
	public ResponseEntity<OrderPricingResponse> calculateOrderPrice(@Valid @RequestBody OrderPricingRequest request) {

		return ResponseEntity.ok(orderPricingService.calculateOrderPrice(request));
	}
}