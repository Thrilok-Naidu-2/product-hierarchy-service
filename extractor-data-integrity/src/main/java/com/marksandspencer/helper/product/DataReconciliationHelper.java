package com.marksandspencer.helper.product;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;

public class DataReconciliationHelper {

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

    public static long getLongForString(String string) {
        if (string != null && !string.isEmpty()) {
            return Long.parseLong(string);
        }
        return 0L;
    }
}