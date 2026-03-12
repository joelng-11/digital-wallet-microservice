package com.xcel.wallet.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class NewCreditRequest {

	private Long userId;

	private BigDecimal amount;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

}