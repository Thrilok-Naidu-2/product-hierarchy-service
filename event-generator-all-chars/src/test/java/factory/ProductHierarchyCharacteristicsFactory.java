package factory;

import com.marksandspencer.extractor.domain.AttributeValues;
import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.domain.kafka.ProductHierarchyCharacteristicsNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyCharacteristicsEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ProductHierarchyCharacteristicsFactory {

    private static final String DATA = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private static final String OPERATION_TYPE = "replace";

    private static final String DEFAULT_PRODUCT_HIERARCHY_ID = "F2-FD";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.producthierarchychars.all";

    private static final String SOURCE = "/api/producthierarchy/v1";

    private static final String SUBJECT = "/api/producthierarchy/v1/characteristics/";

    private static final String CONTENT_TYPE = "application/json";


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

    private static final String IDOC = "0000003935588629";

    public static RawProductHierarchyCharacteristicsEvent buildRawProductHierarchyCharacteristicsEvent() {

        RawProductHierarchyCharacteristicsEvent rawProductHierarchyCharacteristicsEvent = new RawProductHierarchyCharacteristicsEvent();
        RawProductHierarchyCharacteristicsEvent.ClusterTime clusterTime = new RawProductHierarchyCharacteristicsEvent.ClusterTime();
        RawProductHierarchyCharacteristicsEvent.ClusterTimeStamp clusterTimeStamp = new RawProductHierarchyCharacteristicsEvent.ClusterTimeStamp();
        clusterTimeStamp.setT(1612447509L);
        clusterTime.setClusterTimeStamp(clusterTimeStamp);
        rawProductHierarchyCharacteristicsEvent.setClusterTime(clusterTime);
        RawProductHierarchyCharacteristicsEvent.DocumentKey documentKey = new RawProductHierarchyCharacteristicsEvent.DocumentKey();
        documentKey.setId(DEFAULT_PRODUCT_HIERARCHY_ID);
        rawProductHierarchyCharacteristicsEvent.setDocumentKey(documentKey);
        com.marksandspencer.extractor.domain.kafka.ProductHierarchyCharacteristicsNode fullDocument = buildFullDocument();
        rawProductHierarchyCharacteristicsEvent.setFullDocument(fullDocument);
        RawProductHierarchyCharacteristicsEvent.IdData idData = new RawProductHierarchyCharacteristicsEvent.IdData();
        idData.setData(DATA);
        rawProductHierarchyCharacteristicsEvent.setId(idData);
        rawProductHierarchyCharacteristicsEvent.setOperationType(OPERATION_TYPE);
        return rawProductHierarchyCharacteristicsEvent;
    }

    private static ProductHierarchyCharacteristicsNode buildFullDocument() {
        com.marksandspencer.extractor.domain.kafka.ProductHierarchyCharacteristicsNode productHierarchyCharacteristicsNode = new com.marksandspencer.extractor.domain.kafka.ProductHierarchyCharacteristicsNode();
        productHierarchyCharacteristicsNode.setId(ID);
        productHierarchyCharacteristicsNode.setStaffDiscount(STAFF_DISCOUNT);
        productHierarchyCharacteristicsNode.setGiftReceipt(GIFT_RECEIPT);
        productHierarchyCharacteristicsNode.setWasteDiscountPerc(WASTE_DISCOUNT_PERCENTAGE);
        productHierarchyCharacteristicsNode.setVatTaxCode(VAT_TAX_CODE);
        final List<AttributeValues> attributes = new ArrayList<>();
        AttributeValues attributeValuesData = new AttributeValues();
        attributeValuesData.setGroup(ATTRIBUTE_GROUP);
        attributeValuesData.setName(ATTRIBUTE_NAME);
        attributeValuesData.setValue(ATTRIBUTE_VALUE);
        attributes.add(attributeValuesData);
        productHierarchyCharacteristicsNode.setAttributes(attributes);
        productHierarchyCharacteristicsNode.setHospitalityInd(HOSPITALITY_INDICATOR);
        productHierarchyCharacteristicsNode.setReportSeqNr(REPORT_SEQNR);
        return productHierarchyCharacteristicsNode;
    }

    private static com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode buildData() {

        com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode productHierarchyCharacteristicsNode = new com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode();
        productHierarchyCharacteristicsNode.setId(ID);
        productHierarchyCharacteristicsNode.setStaffDiscount(STAFF_DISCOUNT);
        productHierarchyCharacteristicsNode.setGiftReceipt(GIFT_RECEIPT);
        productHierarchyCharacteristicsNode.setWasteDiscountPerc(WASTE_DISCOUNT_PERCENTAGE);
        productHierarchyCharacteristicsNode.setVatTaxCode(VAT_TAX_CODE);
        final List<AttributeValues> attributes = new ArrayList<>();
        AttributeValues attributeValuesData = new AttributeValues();
        attributeValuesData.setGroup(ATTRIBUTE_GROUP);
        attributeValuesData.setName(ATTRIBUTE_NAME);
        attributeValuesData.setValue(ATTRIBUTE_VALUE);
        attributes.add(attributeValuesData);
        productHierarchyCharacteristicsNode.setAttributes(attributes);
        productHierarchyCharacteristicsNode.setHospitalityInd(HOSPITALITY_INDICATOR);
        productHierarchyCharacteristicsNode.setReportSeqNr(REPORT_SEQNR);
        return productHierarchyCharacteristicsNode;
    }

    public static ProductHierarchyCharacteristicsEvent buildProductHierarchyEvent() {
        ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent = new ProductHierarchyCharacteristicsEvent();
        productHierarchyCharacteristicsEvent.setDatacontenttype(CONTENT_TYPE);
        productHierarchyCharacteristicsEvent.setId(DATA);
        productHierarchyCharacteristicsEvent.setSource(SOURCE);
        productHierarchyCharacteristicsEvent.setSpecversion(SPEC_VERSION);
        final Instant instant = Instant.parse("2021-02-05T17:40:36Z");
        productHierarchyCharacteristicsEvent.setTime(instant);
        productHierarchyCharacteristicsEvent.setType(TYPE);
        productHierarchyCharacteristicsEvent.setSubject(SUBJECT);
        productHierarchyCharacteristicsEvent.setIdoc(IDOC);
        com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode productHierarchyCharacteristicsNode = buildData();
        productHierarchyCharacteristicsEvent.setData(productHierarchyCharacteristicsNode);
        return productHierarchyCharacteristicsEvent;
    }
}
