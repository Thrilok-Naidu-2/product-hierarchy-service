package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;

import java.time.Instant;
import java.util.Arrays;

public class NodeCharacteristicsFactory {

    public static NodeCharacteristics buildNodeCharacteristics(final String id) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);
        nodeCharacteristics.setSourceTransactionId("0000003935588629");
        nodeCharacteristics.setLastUpdated(Instant.parse("2023-01-18T09:10:15.186Z"));
        nodeCharacteristics.setLastUpdatedSource(Instant.parse("2022-10-26T09:10:15.186Z"));
        return nodeCharacteristics;
    }

    public static NodeCharacteristics buildNodeCharacteristicsfromNode(final String id, final String attGroup, String attGroupName, String attGroupValue) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);
        nodeCharacteristics.setStaffDiscount("Z");
        nodeCharacteristics.setGiftReceipt(true);
        nodeCharacteristics.setWasteDiscountPerc("75");
        nodeCharacteristics.setReportSeqNr("YN");
        nodeCharacteristics.setAttributes(Arrays.asList(new NodeAttribute(attGroup, attGroupName, attGroupValue)));
        return nodeCharacteristics;
    }
}
