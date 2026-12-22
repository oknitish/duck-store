package com.duckstore.warehouse.service;

import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.DuckResponse;
import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.repository.DuckRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DuckService {

    private final DuckRepository duckRepository;

    @Transactional
    public DuckResponse addDuck(AddDuckRequest request) {

        log.info("Adding duck: color={}, size={}, quantity={}",
                request.color(),
                request.size(),
                request.quantity());

        duckRepository.addOrMergeDuck(
                request.color().name(),
                request.size().name(),
                request.price(),
                request.quantity()
        );

        Duck duck = duckRepository
                .findByColorAndSizeAndPriceAndDeletedFalse(
                        request.color(),
                        request.size(),
                        request.price()
                )
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Saved duck record not found"));

        return new DuckResponse(
                duck.getId(),
                duck.getColor(),
                duck.getSize(),
                duck.getPrice(),
                duck.getQuantity()
        );
    }
}