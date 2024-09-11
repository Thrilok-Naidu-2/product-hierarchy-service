package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.event.ProductHierarchyEvent;
import com.marksandspencer.extractor.domain.event.ProductHierarchyNode;

import java.time.Instant;


public class ProductHierarchyEventFactory {

    private static final String SOURCE_PATH = "/api/producthierarchy/v1";

    private static final String GET_PRODUCT_PATH = "/api/producthierarchy/v1/id/";

    private static final String CONTENT_TYPE = "application/json";

    private static final String ID = "8263240614000000012B022C0100296E5A100466396FD89C6A4E46B869C9C39CCB3293463C5F6964003C46322D4644000004";

    private static final String IDOC = "0000003935588629";


    public static ProductHierarchyEvent buildProductEvent() {

        ProductHierarchyNode productHierarchy = ProductHierarchyFactory.getProductHierarchy();
        ProductHierarchyEvent productEvent = new ProductHierarchyEvent();
        productEvent.setData(productHierarchy);
        productEvent.setDatacontenttype(CONTENT_TYPE);
        productEvent.setId(ID);
        productEvent.setIdoc(IDOC);
        productEvent.setSource(SOURCE_PATH);
        productEvent.setSpecversion("1.0");
        productEvent.setSubject(GET_PRODUCT_PATH + productHierarchy.getValue());
        final Instant instant = Instant.parse("2021-01-08T19:32:41Z");
        productEvent.setTime(instant);
        productEvent.setType("enterpriseservices.producthierarchy.all");
        return productEvent;
    }
}