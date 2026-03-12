package com.xcel.wallet.entity;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table("users")
public class User {

	// PRIMARY KEY
	// AUTO INCREMENT (NUMERIC)
	@Id
	private Long id;

	// USER NAME
	private String name;

	// USER EMAIL (UNIQUE)
	private String email;

	// USER BALANCE
	private BigDecimal balance;

	// FORMATTED AMOUNT
	public String getAmountFormatted() {
		if (balance == null) {
			return null;
		}

		return "MYR " + balance.setScale(2);
	}

	@Version
	private Long version;
}