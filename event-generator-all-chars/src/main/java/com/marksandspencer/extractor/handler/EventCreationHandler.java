package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/producthierarchy/v1";

    private static final String SUBJECT = "/api/producthierarchy/v1/characteristics/";

    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.producthierarchychars.all";

    private static final String OP_DEL = "delete";


    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    private enum EventType {
        delete("deleted"),
        replace("replaced"),
        insert("inserted");

        private final String value;

        private EventType(String value) {
            this.value = value;
        }

        public String getEventType() {
            return value;
        }
    }

    public void process(final RawProductHierarchyCharacteristicsEvent rawProductHierarchyCharacteristicsEvent) {
        final ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent = buildEvent(rawProductHierarchyCharacteristicsEvent);
        try {
            kafkaMessageSender.sendMessage(productHierarchyCharacteristicsEvent);
        } catch (Exception e) {
            logger.error("Error occurred while sending Product Hierarchy Characteristics Event", productHierarchyCharacteristicsEvent.toString());
        }
    }

    public ProductHierarchyCharacteristicsEvent buildEvent(RawProductHierarchyCharacteristicsEvent rawProductHierarchyCharacteristicsEvent) {
        ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent = new ProductHierarchyCharacteristicsEvent();
        RawProductHierarchyCharacteristicsEvent.DocumentKey documentKey = rawProductHierarchyCharacteristicsEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = documentKey.getId();
            productHierarchyCharacteristicsEvent.setSubject(SUBJECT + articleId);
        }
        productHierarchyCharacteristicsEvent.setDatacontenttype(CONTENT_TYPE);
        productHierarchyCharacteristicsEvent.setSource(SOURCE);
        productHierarchyCharacteristicsEvent.setSpecversion(SPEC_VERSION);
        RawProductHierarchyCharacteristicsEvent.IdData idData = rawProductHierarchyCharacteristicsEvent.getId();
        String id = idData.getData();
        productHierarchyCharacteristicsEvent.setId(id);
        String rawEventType = rawProductHierarchyCharacteristicsEvent.getOperationType();
        productHierarchyCharacteristicsEvent.setType(TYPE + "." + EventType.valueOf(rawEventType).getEventType());
        RawProductHierarchyCharacteristicsEvent.ClusterTime clusterTime = rawProductHierarchyCharacteristicsEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        productHierarchyCharacteristicsEvent.setTime(time);
        if (rawEventType.equals(OP_DEL)) {
            productHierarchyCharacteristicsEvent.setData(null);
        } else {
            ProductHierarchyCharacteristicsNode fullProduct = mapProductHierarchy(rawProductHierarchyCharacteristicsEvent, productHierarchyCharacteristicsEvent);
            productHierarchyCharacteristicsEvent.setData(fullProduct);
        }

        return productHierarchyCharacteristicsEvent;
    }

    private ProductHierarchyCharacteristicsNode mapProductHierarchy(final RawProductHierarchyCharacteristicsEvent rawProductHierarchyCharacteristicsEvent, final ProductHierarchyCharacteristicsEvent productCharacteristicsEvent) {

        ProductHierarchyCharacteristicsNode productHierarchyCharacteristicsNode = new ProductHierarchyCharacteristicsNode();
        productHierarchyCharacteristicsNode.setId(rawProductHierarchyCharacteristicsEvent.getFullDocument().getId());
        productHierarchyCharacteristicsNode.setStaffDiscount(rawProductHierarchyCharacteristicsEvent.getFullDocument().getStaffDiscount());
        productHierarchyCharacteristicsNode.setGiftReceipt(rawProductHierarchyCharacteristicsEvent.getFullDocument().getGiftReceipt());
        productHierarchyCharacteristicsNode.setWasteDiscountPerc(rawProductHierarchyCharacteristicsEvent.getFullDocument().getWasteDiscountPerc());
        productHierarchyCharacteristicsNode.setVatTaxCode(rawProductHierarchyCharacteristicsEvent.getFullDocument().getVatTaxCode());
        productHierarchyCharacteristicsNode.setAttributes(rawProductHierarchyCharacteristicsEvent.getFullDocument().getAttributes());
        productHierarchyCharacteristicsNode.setHospitalityInd(rawProductHierarchyCharacteristicsEvent.getFullDocument().getHospitalityInd());
        productHierarchyCharacteristicsNode.setReportSeqNr(rawProductHierarchyCharacteristicsEvent.getFullDocument().getReportSeqNr());
        return productHierarchyCharacteristicsNode;

    }


}
