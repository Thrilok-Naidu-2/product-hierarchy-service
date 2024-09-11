package com.marksandspencer.helper.product;


import org.junit.jupiter.api.Test;

import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class DataReconciliationHelperTest {

    public static final String DATE_TIME_STRING_1 = "11.11.2011 00:00:00";

    public static final String TIMESTAMP = "2011-11-11T00:00:00Z";

    public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

    @Test
    public void testGetInstantForDateTimeIfDateTimeIsCorrectValue() {
        assertEquals(DataReconciliationHelper.getInstantForDateTime(DATE_TIME_STRING_1, DATETIME_PATTERN).toString(), TIMESTAMP);
    }

    @Test
    public void testGetInstantForDateTimeIThrowExceptionForWrongDate() {
        assertThrows(DateTimeParseException.class, () -> {
            assertEquals(DataReconciliationHelper.getInstantForDateTime("11.11.2011 11.11:11", DATETIME_PATTERN).toString(), TIMESTAMP);
        });
    }

    @Test
    public void testGetLongForStringCorrectValue() {
        assertEquals(1458L, DataReconciliationHelper.getLongForString("1458"));
    }

    @Test
    public void testGetLongForStringEmptyValue() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(""));
    }

    @Test
    public void testGetLongForString() {
        assertEquals(0L, DataReconciliationHelper.getLongForString(null));
    }
}
