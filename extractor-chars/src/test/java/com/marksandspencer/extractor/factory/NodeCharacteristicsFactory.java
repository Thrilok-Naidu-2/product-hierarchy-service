package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;

public class NodeCharacteristicsFactory {

    public static NodeCharacteristics buildNodeCharacteristics(final String id) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);

        return nodeCharacteristics;
    }

    public static NodeCharacteristics buildNodeCharacteristicsfromNode(final String id, final String attGroup, String attGroupName, String attGroupValue) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(id);
        nodeCharacteristics.setStaffDiscount(true);
        nodeCharacteristics.setGiftReceipt(true);
        nodeCharacteristics.setWasteDiscountPerc("75");
        return nodeCharacteristics;
    }
}
