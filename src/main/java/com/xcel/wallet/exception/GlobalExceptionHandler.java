package com.xcel.wallet.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// USER NOT FOUND
	@ExceptionHandler(UserNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public Mono<String> handleUserNotFound(UserNotFoundException ex) {

		log.error("UserNotFoundException: {}", ex.getMessage());

		return Mono.just(ex.getMessage());
	}

	// INSUFFICIENT BALANCE
	@ExceptionHandler(InsufficientBalanceException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Mono<String> handleInsufficientBalance(InsufficientBalanceException ex) {

		log.error("InsufficientBalanceException: {}", ex.getMessage());

		return Mono.just(ex.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public Mono<String> handleIllegalArgument(IllegalArgumentException ex) {

		log.error("IllegalArgumentException: {}", ex.getMessage());

		return Mono.just(ex.getMessage());
	}

	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public Mono<String> handleGenericException(Exception ex) {

		log.error("Unhandled Exception", ex);

		return Mono.just("Internal server error");
	}

	// RACE CONDITION PREVENTION - OPTIMISTIC LOCKING FAILURE
	@ExceptionHandler(OptimisticLockingFailureException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	public Mono<String> handleOptimisticLock(OptimisticLockingFailureException ex) {
		return Mono.just("Conflicting Transaction! Please Try Again.");
	}
}