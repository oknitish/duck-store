package com.duckstore.common.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {

		Map<String, String> fieldErrors = new LinkedHashMap<>();

		HttpStatus httpStatus = HttpStatus.resolve(status.value());

		String error = httpStatus != null ? httpStatus.getReasonPhrase() : "HTTP Error";

		String message = error;

		String path = ((ServletWebRequest) request).getRequest().getRequestURI();

		if (ex instanceof MethodArgumentNotValidException validationException) {

			message = "Validation failed";

			validationException.getBindingResult().getFieldErrors()
					.forEach(field -> fieldErrors.putIfAbsent(field.getField(),
							field.getDefaultMessage() != null ? field.getDefaultMessage() : "Invalid value"));

		} else if (ex instanceof HttpMessageNotReadableException) {

			message = "Invalid JSON or unsupported field value";

		} else if (ex instanceof ResponseStatusException statusException && statusException.getReason() != null) {

			message = statusException.getReason();
		}

		if (status.is5xxServerError()) {
			log.error("Server error: path={}", path, ex);
			message = "An unexpected error occurred";
		} else {
			log.warn("Request failed: status={}, path={}, message={}", status.value(), path, message);
		}

		ApiError apiError = new ApiError(Instant.now(), status.value(), error, message, path, fieldErrors);

		return super.handleExceptionInternal(ex, apiError, headers, status, request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Object> handleUnexpectedException(Exception ex, WebRequest request) {

		return handleExceptionInternal(ex, null, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
	}
}