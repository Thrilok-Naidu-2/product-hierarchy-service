package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.domain.persistence.StaffDiscountIndicator;

import java.util.Arrays;

public class NodeCharacteristicsFactory {

    public static NodeCharacteristics buildNodeCharacteristics(final String id) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);

        return nodeCharacteristics;
    }

    public static NodeCharacteristics buildNodeCharacteristicsfromNode(final String id, final String attGroup, String attGroupName, String attGroupValue) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);
        nodeCharacteristics.setStaffDiscount(StaffDiscountIndicator.M);
        nodeCharacteristics.setGiftReceipt(true);
        nodeCharacteristics.setWasteDiscountPerc("75");
        nodeCharacteristics.setReportSeqNr("YN");
        nodeCharacteristics.setAttributes(Arrays.asList(new NodeAttribute(attGroup, attGroupName, attGroupValue)));
        return nodeCharacteristics;
    }
}
