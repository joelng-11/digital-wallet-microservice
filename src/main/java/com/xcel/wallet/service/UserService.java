package com.xcel.wallet.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.xcel.wallet.dto.CreateNewUserRequest;
import com.xcel.wallet.entity.User;
import com.xcel.wallet.exception.UserNotFoundException;
import com.xcel.wallet.repository.UserRepository;
import com.xcel.wallet.util.ValidationUtil;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class UserService {

	private static final Logger log = LoggerFactory.getLogger(UserService.class);

	@Autowired
	private UserRepository userRepo;

	private User newUser(String name, String email) {

		User user = new User();
		user.setName(name);
		user.setEmail(email);
		user.setBalance(BigDecimal.ZERO);

		return user;
	}

	@Transactional
	public Mono<User> createUser(CreateNewUserRequest request) {

		if (request == null) {
			throw new IllegalArgumentException("Request body cannot be null");
		}

		String email = ValidationUtil.normalizeEmail(request.getEmail());
		String name = ValidationUtil.normalizeName(request.getName());

		ValidationUtil.validateEmail(email);
		ValidationUtil.validateName(name);

		log.info("REQUEST - Create New User [ name: {}, email: {} ]", name, email);

		return userRepo.findUserByEmail(email)
				.flatMap(u -> Mono.<User>error(new IllegalArgumentException("Email taken!")))
				.switchIfEmpty(userRepo.save(newUser(name, email)))
				.doOnSuccess(u -> log.info("New User Created - id: {}", u.getId()))
				.doOnError(ex -> log.error("Error Creating New User", ex));
	}

	public Mono<User> getUser(Long id) {

		Long userId = ValidationUtil.normalizeUserId(id);

		log.info("REQUEST - Get User [ id: {} ]", userId);

		return userRepo.findById(userId)
				.switchIfEmpty(Mono.error(new UserNotFoundException("User not found")));
	}

	// DEBUG - GET ALL USERS
	public Flux<User> getAllUsers() {

		log.info("DEBUG - GET ALL USER ");

		return userRepo.findAll()
				.switchIfEmpty(Mono.error(new UserNotFoundException("No users found")));
	}

}