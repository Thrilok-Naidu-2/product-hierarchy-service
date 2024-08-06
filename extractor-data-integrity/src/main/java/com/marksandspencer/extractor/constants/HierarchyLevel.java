package com.marksandspencer.extractor.constants;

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

}
