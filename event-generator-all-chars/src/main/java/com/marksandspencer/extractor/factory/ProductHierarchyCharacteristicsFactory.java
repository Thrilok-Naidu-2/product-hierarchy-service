package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.AttributeValues;
import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode;

import java.util.ArrayList;
import java.util.List;

public class ProductHierarchyCharacteristicsFactory {

    private static final String ID = "G5-T01";

    private static final String STAFF_DISCOUNT = "M";

    private static final Boolean GIFT_RECEIPT = false;

    private static final String WASTE_DISCOUNT_PERCENTAGE = "75";

    private static final String VAT_TAX_CODE = "1";

    private static final String ATTRIBUTE_GROUP = "GEN02";

    private static final String ATTRIBUTE_VALUE = "F6-F01C";

    private static final String ATTRIBUTE_NAME = "X";

    private static final String HOSPITALITY_INDICATOR = "hospitality";

    private static final String REPORT_SEQNR = "SY";

    public static ProductHierarchyCharacteristicsNode getProductHierarchyCharacteristics() {
        ProductHierarchyCharacteristicsNode productHierarchyCharacteristicsNode = new ProductHierarchyCharacteristicsNode();
        productHierarchyCharacteristicsNode.setId(ID);
        productHierarchyCharacteristicsNode.setStaffDiscount(STAFF_DISCOUNT);
        productHierarchyCharacteristicsNode.setGiftReceipt(GIFT_RECEIPT);
        productHierarchyCharacteristicsNode.setWasteDiscountPerc(WASTE_DISCOUNT_PERCENTAGE);
        productHierarchyCharacteristicsNode.setVatTaxCode(VAT_TAX_CODE);
        final List<AttributeValues> attributes = new ArrayList<>();
        AttributeValues attributeValues = new AttributeValues();
        attributeValues.setGroup(ATTRIBUTE_GROUP);
        attributeValues.setValue(ATTRIBUTE_VALUE);
        attributeValues.setName(ATTRIBUTE_NAME);
        attributes.add(attributeValues);
        productHierarchyCharacteristicsNode.setHospitalityInd(HOSPITALITY_INDICATOR);
        productHierarchyCharacteristicsNode.setReportSeqNr(REPORT_SEQNR);
        return productHierarchyCharacteristicsNode;
    }
}
