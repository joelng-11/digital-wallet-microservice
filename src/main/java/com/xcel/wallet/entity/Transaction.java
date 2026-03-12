package com.xcel.wallet.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;

@Data
@Table("transactions")
public class Transaction {

	// PRIMARY KEY
	// AUTO INCREMENT
	// 'T_000001', 'T_000002', ...
	@Id
	@JsonIgnore
	private Long id;

	// FORMATTED TRANSACTION CODE
	public String getTxnCode() {
		if (id == null) {
			return null;
		}

		return String.format("T_%06d", id);
	}

	// TRANSACTION TYPE [ CREDIT / DEBIT / TRANSFER ]
	private String type;

	// TRANSACTION AMOUNT
	private BigDecimal amount;

	// FORMATTED AMOUNT
	public String getAmountFormatted() {
		if (amount == null) {
			return null;
		}

		return "MYR " + amount.setScale(2);
	}

	// SENDER USER ID (WHEN TRANSFER)
	@Column("sender_id")
	private Long senderId;

	// RECIPIENT USER ID (WHEN TRANSFER)
	@Column("recipient_id")
	private Long recipientId;

	// TRANSACTION TIMESTAMP
	private LocalDateTime timestamp;

}