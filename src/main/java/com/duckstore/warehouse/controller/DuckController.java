package com.duckstore.warehouse.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.DuckResponse;
import com.duckstore.warehouse.dto.UpdateDuckRequest;
import com.duckstore.warehouse.service.DuckService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ducks")
@RequiredArgsConstructor
public class DuckController {

	private final DuckService duckService;

	@PostMapping
	public ResponseEntity<DuckResponse> addDuck(@Valid @RequestBody AddDuckRequest request) {

		return ResponseEntity.ok(duckService.addDuck(request));
	}

	@GetMapping
	public ResponseEntity<List<DuckResponse>> getAllDucks(@RequestParam(defaultValue = "desc") String direction) {
		return ResponseEntity.ok(duckService.getAllDucks(direction));
	}

	@PutMapping("/{id}")
	public ResponseEntity<DuckResponse> updateDuck(@PathVariable Integer id,
			@Valid @RequestBody UpdateDuckRequest request) {
		return ResponseEntity.ok(duckService.updateDuck(id, request));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteDuck(@PathVariable Integer id) {
		duckService.deleteDuck(id);
		return ResponseEntity.noContent().build();
	}
}