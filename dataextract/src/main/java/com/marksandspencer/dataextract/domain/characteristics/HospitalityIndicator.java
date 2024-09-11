package com.marksandspencer.dataextract.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum HospitalityIndicator {

    HOSPITALITY("hospitality"),
    CORE("core"),
    HYBRID("hybrid"),
    NOT_DEFINED("NotDefined");

    private String value;

    private static final Map<String, HospitalityIndicator> CONSTANTS = new HashMap<String, HospitalityIndicator>(4);

    static {
        for (HospitalityIndicator c : values()) {
            CONSTANTS.put(c.value, c);
        }
    }

    HospitalityIndicator(final String value) {
        this.value = value;
    }

    /**
     * Map the string values of HospitalityIndicator to the enum.
     *
     * @param value
     *         string name of the HospitalityIndicator
     * @return State enum matching the HospitalityIndicator
     */
    @JsonCreator
    public static HospitalityIndicator fromValue(final String value) {
        final HospitalityIndicator constant = CONSTANTS.get(value);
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