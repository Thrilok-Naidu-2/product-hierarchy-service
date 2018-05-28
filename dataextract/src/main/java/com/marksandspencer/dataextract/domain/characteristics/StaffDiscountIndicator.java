package com.marksandspencer.dataextract.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum StaffDiscountIndicator {

	S("S"),
	Z("Z"),
	M("M"),
	W("W"),
	Y("Y"),
	N("N"),
	NIL("NIL");

	private String value;

	private static final Map<String, StaffDiscountIndicator> CONSTANTS = new HashMap<String, StaffDiscountIndicator>(6);

	static {
		for (StaffDiscountIndicator c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	StaffDiscountIndicator(final String value) {
		this.value = value;
	}

	/**
	 * Map the string values of StaffDiscountIndicator to the enum.
	 *
	 * @param value
	 * 		string name of the StaffDiscountIndicator
	 * @return State enum matching the StaffDiscountIndicator
	 */
	@JsonCreator
	public static StaffDiscountIndicator fromValue(final String value) {
		final StaffDiscountIndicator constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException(value);
		} else {
			return constant;
		}
	}

	@Override
	public String toString() {
		return this.value;
	}

	@JsonValue
	public String value() {
		return this.value;
	}
}