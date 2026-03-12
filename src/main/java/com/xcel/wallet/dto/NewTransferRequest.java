package com.xcel.wallet.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class NewTransferRequest {

	private Long senderId;
	private Long recipientId;

	private BigDecimal amount;

	public Long getSenderId() {
		return senderId;
	}

	public void setSenderId(Long senderId) {
		this.senderId = senderId;
	}

	public Long getRecipientId() {
		return recipientId;
	}

	public void setRecipientId(Long recipientId) {
		this.recipientId = recipientId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

}