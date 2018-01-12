package com.marksandspencer.extractor.domain.persistence;

import com.marksandspencer.utils.logging.LoggingConstants;

import static java.util.Arrays.stream;

public enum WasteDiscountPercent {

    FIFTY_PERCENT("50"),
    SEVENTY_FIVE_PERCENT("75"),
    NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

    private final String percent;

    WasteDiscountPercent(final String percent) {
        this.percent = percent;
    }

    public String getPercent() {
        return percent;
    }

    public static WasteDiscountPercent fromPercent(final String percent) {
        return stream(WasteDiscountPercent.values()).filter(value -> value.getPercent().equals(percent)).findFirst().orElse(null);
    }

    public static boolean isValid(final String percent) {
        return fromPercent(percent) != null;
    }

}
