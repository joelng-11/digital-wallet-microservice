package com.xcel.wallet.repository;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.xcel.wallet.entity.User;

import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<User, Long> {

	Mono<User> findUserByEmail(String email);

}