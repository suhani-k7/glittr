package com.quickdrop.quickdrop.common;

import java.util.Map;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Turns every exception into an {@link ApiError}. The parent class covers Spring's own web errors. */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler
	ResponseEntity<ApiError> handleApiException(ApiException e) {
		return error(e.getStatus(), e.getMessage());
	}

	@ExceptionHandler
	ResponseEntity<ApiError> handleNotLoggedIn(AuthenticationException e) {
		return error(HttpStatus.UNAUTHORIZED, "Please log in");
	}

	@ExceptionHandler
	ResponseEntity<ApiError> handleForbidden(AccessDeniedException e) {
		return error(HttpStatus.FORBIDDEN, "You are not allowed to do this");
	}

	// Services check for duplicates first. This catches two requests racing past that check.
	@ExceptionHandler
	ResponseEntity<ApiError> handleConstraintViolation(DataIntegrityViolationException e) {
		log.warn("Database constraint violated", e);
		return error(HttpStatus.CONFLICT, "This conflicts with existing data");
	}

	@ExceptionHandler
	ResponseEntity<ApiError> handleUnexpected(Exception e) {
		log.error("Unexpected error", e);
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong");
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Map<String, String> fields = new TreeMap<>();
		e.getBindingResult().getFieldErrors()
				.forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
		return new ResponseEntity<>(new ApiError(status.value(), "Some fields are invalid", fields), headers, status);
	}

	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		String message = e.getAllErrors().getFirst().getDefaultMessage();
		return new ResponseEntity<>(new ApiError(status.value(), message), headers, status);
	}

	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		String message = body instanceof ProblemDetail problem && problem.getDetail() != null
				? problem.getDetail() : "Invalid request";
		return new ResponseEntity<>(new ApiError(status.value(), message), headers, status);
	}

	private ResponseEntity<ApiError> error(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(new ApiError(status.value(), message));
	}
}
