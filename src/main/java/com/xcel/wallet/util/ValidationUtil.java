package com.xcel.wallet.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ValidationUtil {

	private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
	private static final String NAME_REGEX = "^[A-Za-z ]{2,50}$";

	public static String normalizeEmail(String email) {

		if (email == null) {
			throw new IllegalArgumentException("Email cannot be null");
		}

		return email.trim().toLowerCase();
	}

	public static void validateEmail(String email) {

		if (!email.matches(EMAIL_REGEX)) {
			throw new IllegalArgumentException("Invalid email format");
		}
	}

	public static String normalizeName(String name) {

		if (name == null) {
			throw new IllegalArgumentException("Name cannot be null");
		}

		return name.trim().replaceAll("\\s+", " ").toUpperCase();
	}

	public static void validateName(String name) {

		if (!name.matches(NAME_REGEX)) {
			throw new IllegalArgumentException("Invalid name. Only letters and spaces allowed.");
		}
	}

	public static Long normalizeUserId(Long userId) {

		if (userId == null || userId <= 0) {
			throw new IllegalArgumentException("Invalid user id");
		}

		return userId;
	}

	public static BigDecimal normalizeAmount(BigDecimal amount) {

		// AMOUNT CANNOT BE NULL
		if (amount == null) {
			throw new IllegalArgumentException("Amount cannot be null");
		}

		// AMOUNT MUST BE GREATER THAN ZERO
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero");
		}

		// XXXX.XXX ( > 2 DECIMAL PLACES )
		if (amount.scale() > 2) {
			throw new IllegalArgumentException("Amount cannot have more than 2 decimal places");
		}

		// NORMALIZE LEADING ZEROS AND ENSURE 2 DECIMALS FORMATTING
		return amount.stripTrailingZeros().setScale(2, RoundingMode.UNNECESSARY);
	}
}