package com.xcel.wallet.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.xcel.wallet.entity.Transaction;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TransactionRepository extends ReactiveCrudRepository<Transaction, Long> {

	// GET TRANSACTION BY TRANSACTION ID
	Mono<Transaction> findById(Long id);

	// GET TRANSACTION BY SENDER ID
	Flux<Transaction> findBySenderId(Long senderId);

	// GET TRANSACTION BY RECIPIENT ID
	Flux<Transaction> findByRecipientId(Long recipientId);

}