package com.xcel.wallet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.xcel.wallet.dto.CreateNewUserRequest;
import com.xcel.wallet.service.UserService;

import reactor.test.StepVerifier;

@SpringBootTest
class UserServiceTest {

	@Autowired
	private UserService userService;

	@Test
	void testCreateUser() {

		CreateNewUserRequest request = new CreateNewUserRequest();
		request.setName("Alice");
		request.setEmail("alice@test.com");

		StepVerifier.create(userService.createUser(request))
				.expectNextMatches(user -> user.getEmail().equals("alice@test.com")).verifyComplete();
	}
}