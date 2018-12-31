package com.marksandspencer.producthierarchy.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


public class HierarchyLevelTest {

    private static final String ORGANISATION_CODE = "01";

    private static final String BUSINESS_GROUP_CODE = "02";

    private static final String BUSINESS_UNIT_CODE = "03";

    private static final String DEPARTMENT_GROUP_CODE = "04";

    private static final String DEPARTMENT_CODE = "05";

    private static final String SUB_CATEGORY_CODE = "06";

    private static final String RANGE_CODE = "07";

    private static final String ITEM_CODE = "08";

    @Test
    public void fromCode() {
        assertEquals(HierarchyLevel.fromCode(ORGANISATION_CODE), HierarchyLevel.ORGANISATION);
        assertEquals(HierarchyLevel.fromCode(BUSINESS_GROUP_CODE), HierarchyLevel.BUSINESS_GROUP);
        assertEquals(HierarchyLevel.fromCode(BUSINESS_UNIT_CODE), HierarchyLevel.BUSINESS_UNIT);
        assertEquals(HierarchyLevel.fromCode(DEPARTMENT_GROUP_CODE), HierarchyLevel.DEPARTMENT_GROUP);
        assertEquals(HierarchyLevel.fromCode(DEPARTMENT_CODE), HierarchyLevel.DEPARTMENT);
        assertEquals(HierarchyLevel.fromCode(SUB_CATEGORY_CODE), HierarchyLevel.SUB_CATEGORY);
        assertEquals(HierarchyLevel.fromCode(RANGE_CODE), HierarchyLevel.RANGE);
        assertEquals(HierarchyLevel.fromCode(ITEM_CODE), HierarchyLevel.ITEM);
    }

    @Test
    public void validCodesExactMatches() {
        assertTrue(HierarchyLevel.isValid(ORGANISATION_CODE));
        assertTrue(HierarchyLevel.isValid(BUSINESS_GROUP_CODE));
        assertTrue(HierarchyLevel.isValid(BUSINESS_UNIT_CODE));
        assertTrue(HierarchyLevel.isValid(DEPARTMENT_GROUP_CODE));
        assertTrue(HierarchyLevel.isValid(DEPARTMENT_CODE));
        assertTrue(HierarchyLevel.isValid(SUB_CATEGORY_CODE));
        assertTrue(HierarchyLevel.isValid(RANGE_CODE));
        assertTrue(HierarchyLevel.isValid(ITEM_CODE));
    }

    @Test
    public void invalidCodesSameNumberButNotExactMatch() {
        assertFalse(HierarchyLevel.isValid("1"));
        assertFalse(HierarchyLevel.isValid("2"));
        assertFalse(HierarchyLevel.isValid("3"));
        assertFalse(HierarchyLevel.isValid("4"));
        assertFalse(HierarchyLevel.isValid("5"));
        assertFalse(HierarchyLevel.isValid("6"));
        assertFalse(HierarchyLevel.isValid("7"));
        assertFalse(HierarchyLevel.isValid("8"));
    }

    @Test
    public void invalidCodesOutOfRange() {
        assertFalse(HierarchyLevel.isValid("00"));
        assertFalse(HierarchyLevel.isValid("09"));
        assertFalse(HierarchyLevel.isValid("10"));
        assertFalse(HierarchyLevel.isValid("0a"));
    }

    @Test
    public void invalidCodesBlank() {
        assertFalse(HierarchyLevel.isValid(""));
        assertFalse(HierarchyLevel.isValid(" "));
        assertFalse(HierarchyLevel.isValid(null));
    }


}