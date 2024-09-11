package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode;

import java.time.Instant;


public class ProductHierarchyCharacteristicsEventFactory {

    private static final String SOURCE_PATH = "/api/producthierarchy/v1";

    private static final String GET_PRODUCT_PATH = "/api/producthierarchy/v1/characteristics/";

    private static final String CONTENT_TYPE = "application/json";

    private static final String ID = "8263240614000000012B022C0100296E5A100466396FD89C6A4E46B869C9C39CCB3293463C5F6964003C46322D4644000004";

    private static final String IDOC = "0000003935588629";

    private static final String STAFF_DISCOUNT = "M";

    private static final String GIFT_RECEIPT = "false";

    private static final String WASTE_DISCOUNT_PERCENTAGE = "75";

    private static final String VAT_TAX_CODE = "1";

    private static final String ATTRIBUTE_GROUP = "GEN02";

    private static final String ATTRIBUTE_VALUE = "F6-F01C";

    private static final String ATTRIBUTE_NAME = "X";

    private static final String HOSPITALITY_INDICATOR = "hospitality";

    private static final String REPORT_SEQNR = "SY";

    public static ProductHierarchyCharacteristicsEvent buildProductCharacteristicsEvent() {

        ProductHierarchyCharacteristicsNode productHierarchy = ProductHierarchyCharacteristicsFactory.getProductHierarchyCharacteristics();
        ProductHierarchyCharacteristicsEvent productCharacteristicsEvent = new ProductHierarchyCharacteristicsEvent();
        productCharacteristicsEvent.setData(productHierarchy);
        productCharacteristicsEvent.setDatacontenttype(CONTENT_TYPE);
        productCharacteristicsEvent.setId(ID);
        productCharacteristicsEvent.setIdoc(IDOC);
        productCharacteristicsEvent.setSource(SOURCE_PATH);
        productCharacteristicsEvent.setSpecversion("1.0");
        productCharacteristicsEvent.setSubject(GET_PRODUCT_PATH + productHierarchy.getId());
        final Instant instant = Instant.parse("2021-01-08T19:32:41Z");
        productCharacteristicsEvent.setTime(instant);
        productCharacteristicsEvent.setType("enterpriseservices.producthierarchychars.all");
        return productCharacteristicsEvent;
    }
}