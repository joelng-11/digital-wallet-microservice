package com.xcel.wallet.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xcel.wallet.dto.NewCreditRequest;
import com.xcel.wallet.dto.NewDebitRequest;
import com.xcel.wallet.dto.NewTransferRequest;
import com.xcel.wallet.entity.Transaction;
import com.xcel.wallet.entity.User;
import com.xcel.wallet.service.WalletService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

	@Autowired
	private WalletService walletService;

	@PostMapping("/credit")
	public Mono<User> credit(@RequestBody NewCreditRequest request) {

		return walletService.credit(request);
	}

	@PostMapping("/debit")
	public Mono<User> debit(@RequestBody NewDebitRequest request) {

		return walletService.debit(request);
	}

	@PostMapping("/transfer")
	public Mono<Transaction> transfer(@RequestBody NewTransferRequest request) {

		return walletService.transfer(request);
	}

	@GetMapping("/users/{userId}/balance")
	public Mono<BigDecimal> getBalance(@PathVariable Long userId) {

		return walletService.getBalance(userId);
	}

	// GET TRANSACTION BY TRANSACTION ID
	@GetMapping("/transactions/{txnId}")
	public Mono<Transaction> getTransactionById(@PathVariable Long txnId) {

		return walletService.getTransactionById(txnId);
	}

	// GET TRANSACTIONS BY FROM USER
	@GetMapping("/users/{userId}/transactions/sent")
	public Flux<Transaction> getTransactionsBySenderId(@PathVariable Long userId) {

		return walletService.getTransactionsBySenderId(userId);
	}

	// GET TRANSACTIONS BY TO USER
	@GetMapping("/users/{userId}/transactions/received")
	public Flux<Transaction> getTransactionsByRecipientId(@PathVariable Long userId) {

		return walletService.getTransactionsByRecipientId(userId);
	}

	// DEBUG - GET ALL TRANSACTIONS
	@GetMapping("/debug/all/transactions")
	public Flux<Transaction> getAllTransactions() {

		return walletService.getAllTransactions();
	}

}