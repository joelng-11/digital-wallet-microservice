package com.xcel.wallet;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.xcel.wallet.dto.NewCreditRequest;
import com.xcel.wallet.entity.User;
import com.xcel.wallet.service.WalletService;

import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@SpringBootTest
class WalletServiceTest {

	@Autowired
	private WalletService walletService;

	@Test
	void testCredit() {
		NewCreditRequest request = new NewCreditRequest();
		request.setUserId(1L);
		request.setAmount(new BigDecimal("100"));

		Mono<User> result = walletService.credit(request);

		StepVerifier.create(result)
				.expectNextMatches(user -> user.getBalance().compareTo(new BigDecimal("100.00")) >= 0).verifyComplete();
	}
}