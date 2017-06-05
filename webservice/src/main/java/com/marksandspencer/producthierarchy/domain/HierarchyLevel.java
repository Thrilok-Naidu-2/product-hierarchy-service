package com.marksandspencer.producthierarchy.domain;

import static java.util.Arrays.stream;

public enum HierarchyLevel {

    ORGANISATION("01"),
    BUSINESS_GROUP("02"),
    BUSINESS_UNIT("03"),
    DEPARTMENT_GROUP("04"),
    DEPARTMENT("05"),
    SUB_CATEGORY("06"),
    RANGE("07"),
    ITEM("08");

    private final String code;

    HierarchyLevel(final String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static HierarchyLevel fromCode(final String code) {
        return stream(HierarchyLevel.values()).filter(value -> value.getCode().equals(code)).findFirst().orElse(null);
    }

    public static boolean isValid(final String code) {
        return fromCode(code) != null;
    }

}
