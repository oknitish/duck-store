package com.duckstore.warehouse.controller;

import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.DuckResponse;
import com.duckstore.warehouse.service.DuckService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ducks")
@RequiredArgsConstructor
public class DuckController {

    private final DuckService duckService;

    @PostMapping
    public ResponseEntity<DuckResponse> addDuck(
            @Valid @RequestBody AddDuckRequest request) {

        return ResponseEntity.ok(
                duckService.addDuck(request)
        );
    }
}