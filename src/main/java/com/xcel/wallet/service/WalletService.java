package com.xcel.wallet.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xcel.wallet.dto.NewCreditRequest;
import com.xcel.wallet.dto.NewDebitRequest;
import com.xcel.wallet.dto.NewTransferRequest;
import com.xcel.wallet.entity.Transaction;
import com.xcel.wallet.entity.User;
import com.xcel.wallet.enumType.TransactionType;
import com.xcel.wallet.exception.InsufficientBalanceException;
import com.xcel.wallet.exception.UserNotFoundException;
import com.xcel.wallet.repository.TransactionRepository;
import com.xcel.wallet.repository.UserRepository;
import com.xcel.wallet.util.ValidationUtil;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class WalletService {

	private static final Logger log = LoggerFactory.getLogger(WalletService.class);

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private TransactionRepository txnRepo;

	// DO CREDIT
	@Transactional
	public Mono<User> credit(NewCreditRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Request body cannot be null");
		}

		Long userId = ValidationUtil.normalizeUserId(request.getUserId());

		BigDecimal amount = ValidationUtil.normalizeAmount(request.getAmount());

		log.info("REQUEST - CREDIT [ user: {}, amount: {}, txn type: {} ]", userId, amount, TransactionType.CREDIT);

		return userRepo.findById(userId).flatMap(user -> {

			user.setBalance(user.getBalance().add(amount));

			Transaction txn = new Transaction();

			txn.setType(TransactionType.CREDIT.name());
			txn.setAmount(amount);
			txn.setRecipientId(user.getId());
			txn.setTimestamp(LocalDateTime.now());

			return userRepo.save(user)
					.then(txnRepo.save(txn))
					.thenReturn(user);
		}).switchIfEmpty(Mono.error(new UserNotFoundException("User not found")));
	}

	// DO DEBIT
	@Transactional
	public Mono<User> debit(NewDebitRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Request body cannot be null");
		}

		Long userId = ValidationUtil.normalizeUserId(request.getUserId());

		BigDecimal amount = ValidationUtil.normalizeAmount(request.getAmount());

		log.info("REQUEST - DEBIT [ user: {}, amount: {}, txn type: {} ]", userId, amount, TransactionType.DEBIT);

		return userRepo.findById(userId).flatMap(user -> {

			if (user.getBalance().compareTo(amount) < 0) {
				throw new InsufficientBalanceException("Insufficient balance");
			}

			user.setBalance(user.getBalance().subtract(amount));

			Transaction txn = new Transaction();

			txn.setType(TransactionType.DEBIT.name());
			txn.setAmount(amount);
			txn.setSenderId(user.getId());
			txn.setTimestamp(LocalDateTime.now());

			return userRepo.save(user)
					.then(txnRepo.save(txn))
					.thenReturn(user);
		}).switchIfEmpty(Mono.error(new UserNotFoundException("User not found")));
	}

	// DO TRANSFER
	@Transactional
	public Mono<Transaction> transfer(NewTransferRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Request body cannot be null");
		}

		Long senderId = ValidationUtil.normalizeUserId(request.getSenderId());
		Long recipientId = ValidationUtil.normalizeUserId(request.getRecipientId());
		BigDecimal amount = ValidationUtil.normalizeAmount(request.getAmount());

		if (senderId.equals(recipientId)) {
			throw new IllegalArgumentException("Sender & Recipient Cannot be the same");
		}

		log.info("REQUEST - TRANSFER [ sender: {}, recipient: {}, amount: {} ]", senderId, recipientId, amount);

		return userRepo.findById(senderId).switchIfEmpty(Mono.error(new UserNotFoundException("Sender Not Found")))
				.flatMap(sender -> {

					if (sender.getBalance().compareTo(amount) < 0) {
						return Mono.error(new InsufficientBalanceException("Insufficient Balance!"));
					}

					return userRepo.findById(recipientId)
							.switchIfEmpty(Mono.error(new UserNotFoundException("Recipient Not Found")))
							.flatMap(recipient -> {

								sender.setBalance(sender.getBalance().subtract(amount));
								recipient.setBalance(recipient.getBalance().add(amount));

								Transaction txn = new Transaction();

								txn.setType(TransactionType.TRANSFER.name());
								txn.setAmount(amount);
								txn.setSenderId(senderId);
								txn.setRecipientId(recipientId);
								txn.setTimestamp(LocalDateTime.now());

								return userRepo.save(sender)
										.then(userRepo.save(recipient))
										.then(txnRepo.save(txn));
							});
				});
	}

	// GET USER BALANCE
	public Mono<BigDecimal> getBalance(Long userId) {

		Long id = ValidationUtil.normalizeUserId(userId);

		log.info("REQUEST - GET USER BALANCE [ user : {} ]", id);

		return userRepo.findById(id).map(User::getBalance)
				.switchIfEmpty(Mono.error(new UserNotFoundException("User not found")));
	}

	// GET TRANSACTIONS BY TRANSACTON ID
	public Mono<Transaction> getTransactionById(Long txnId) {

		if (txnId == null || txnId <= 0) {
			throw new IllegalArgumentException("Invalid transaction id");
		}

		log.info("REQUEST - GET TRANSACTION BY ID [ txnId: {} ]", txnId);

		return txnRepo.findById(txnId).switchIfEmpty(Mono.error(new IllegalArgumentException("Transaction not found")));
	}

	// GET TRANSACTIONS BY FROM USER ID
	public Flux<Transaction> getTransactionsBySenderId(Long userId) {

		Long id = ValidationUtil.normalizeUserId(userId);

		log.info("REQUEST - GET TRANSACTIONS BY FROM USER [ userId: {} ]", id);

		return txnRepo.findBySenderId(id).switchIfEmpty(Mono.error(new IllegalArgumentException("Transaction not found")));
	}

	// GET TRANSACTIONS BY TO USER ID
	public Flux<Transaction> getTransactionsByRecipientId(Long userId) {

		Long id = ValidationUtil.normalizeUserId(userId);

		log.info("REQUEST - GET TRANSACTIONS BY TO USER [ userId: {} ]", id);

		return txnRepo.findByRecipientId(id).switchIfEmpty(Mono.error(new IllegalArgumentException("Transaction not found")));
	}

	// DEBUG - GET ALL TRANSACTIONS
	public Flux<Transaction> getAllTransactions() {

		log.info("DEBUG - GET ALL TRANSACTIONS");

		return txnRepo.findAll().switchIfEmpty(Mono.error(new IllegalArgumentException("No transactions found")));
	}

}