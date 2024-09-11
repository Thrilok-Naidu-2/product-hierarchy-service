package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.DeptDescTranslation;

public class DeptDescTranslationRecordFactory {

    private static String nodeId = "F6-F02F";

    private static String description = "SURGELES";

    private static String language = "FR";

    public static DeptDescTranslation.DeptDescTranslationRecord buildDeptDescTranslationrecord() {
        DeptDescTranslation.DeptDescTranslationRecord record = new DeptDescTranslation.DeptDescTranslationRecord();
        record.setNodeId(nodeId);
        record.setDescription(description);
        record.setLanguage(language);
        return record;
    }
}
