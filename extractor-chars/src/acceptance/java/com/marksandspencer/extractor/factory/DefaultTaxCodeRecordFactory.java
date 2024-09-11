package com.marksandspencer.extractor.factory;

import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;

public class DefaultTaxCodeRecordFactory {

    private static String nodeId = "G5-T01";

    private static String taxCode = "1";

    public static DefaultTaxCode.DefaultTaxCodeRecord buildTaxCoderecord() {
        DefaultTaxCode.DefaultTaxCodeRecord record = new DefaultTaxCode.DefaultTaxCodeRecord();
        record.setNodeId(nodeId);
        record.setTaxCode(taxCode);

        return record;
    }
}
