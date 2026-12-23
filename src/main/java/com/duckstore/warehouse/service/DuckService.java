package com.duckstore.warehouse.service;

import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.duckstore.warehouse.dto.AddDuckRequest;
import com.duckstore.warehouse.dto.DuckResponse;
import com.duckstore.warehouse.dto.UpdateDuckRequest;
import com.duckstore.warehouse.entity.Duck;
import com.duckstore.warehouse.repository.DuckRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DuckService {
	private final DuckRepository duckRepository;

	@Transactional
	public DuckResponse addDuck(AddDuckRequest request) {
		log.info("Adding duck: color={}, size={}, quantity={}", request.color(), request.size(), request.quantity());
		try {
			duckRepository.addOrMergeDuck(request.color().name(), request.size().name(), request.price(),
					request.quantity());
		} catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Addition conflicts with inventory constraints", ex);
		}
		Duck duck = duckRepository
				.findByColorAndSizeAndPriceAndDeletedFalse(request.color(), request.size(), request.price())
				.orElseThrow(() -> new IllegalStateException("Saved duck record not found"));
		return toResponse(duck);
	}

	@Transactional(readOnly = true)
	public List<DuckResponse> getAllDucks(String direction) {
		log.debug("Fetching ducks with sort direction: {}", direction);

		List<Duck> ducks = switch (direction.toLowerCase(Locale.ROOT)) {
		case "asc" -> duckRepository.findAllByDeletedFalseOrderByQuantityAsc();
		case "desc" -> duckRepository.findAllByDeletedFalseOrderByQuantityDesc();
		default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort direction");
		};

		return ducks.stream().map(this::toResponse).toList();
	}
	
	private DuckResponse toResponse(Duck duck) {
	    return new DuckResponse(duck.getId(), duck.getColor(), duck.getSize(),
	            duck.getPrice(), duck.getQuantity());
	}
	
	@Transactional
	public DuckResponse updateDuck(Integer id, UpdateDuckRequest request) {
		log.info("Updating duck: id={}, price={}, quantity={}", id, request.price(), request.quantity());

		Duck duck = duckRepository.findActiveForUpdate(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Duck not found"));

		duck.updateInventory(request.price(), request.quantity());

		try {
			duckRepository.flush();
		} catch (DataIntegrityViolationException ex) {
			log.warn("Inventory constraint violation while updating duck: id={}", id);
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Duck update conflicts with inventory constraints",
					ex);
		}

		return toResponse(duck);
	}
	
	@Transactional
	public void deleteDuck(Integer id) {
		log.info("Deleting duck: id={}", id);

		Duck duck = duckRepository.findActiveForUpdate(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Duck not found"));

		duck.markDeleted();
	}
}