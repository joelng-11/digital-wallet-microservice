package com.xcel.wallet.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.xcel.wallet.dto.CreateNewUserRequest;
import com.xcel.wallet.entity.User;
import com.xcel.wallet.service.UserService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/users")
public class UserController {

	@Autowired
	private UserService userService;

	@PostMapping("/create")
	public Mono<User> createUser(@RequestBody CreateNewUserRequest request) {

		return userService.createUser(request);
	}

	@GetMapping("/{id}")
	public Mono<User> getUser(@PathVariable Long id) {

		return userService.getUser(id);
	}

	// DEBUG - GET ALL USERS
	@GetMapping("/debug/all")
	public Flux<User> getAllUsers() {

		return userService.getAllUsers();
	}

}