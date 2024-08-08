package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductHierarchyEvent;
import com.marksandspencer.extractor.domain.event.ProductHierarchyNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyEvent;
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

    private static final String SUBJECT = "/api/producthierarchy/v1/id/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.producthierarchy.all";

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

    public void process(final RawProductHierarchyEvent rawProductHierarchyEvent) {
        final ProductHierarchyEvent productHierarchyEvent = buildEvent(rawProductHierarchyEvent);
        try {
            kafkaMessageSender.sendMessage(productHierarchyEvent);
        } catch (Exception e) {
            logger.error("Error occurred while sending Product Hierarchy Event", productHierarchyEvent.toString());
        }
    }

    public ProductHierarchyEvent buildEvent(RawProductHierarchyEvent rawProductHierarchyEvent) {
        ProductHierarchyEvent productHierarchyEvent = new ProductHierarchyEvent();
        RawProductHierarchyEvent.DocumentKey documentKey = rawProductHierarchyEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = documentKey.getId();
            productHierarchyEvent.setSubject(SUBJECT + articleId);
        }
        productHierarchyEvent.setDatacontenttype(CONTENT_TYPE);
        productHierarchyEvent.setSource(SOURCE);
        productHierarchyEvent.setSpecversion(SPEC_VERSION);
        RawProductHierarchyEvent.IdData idData = rawProductHierarchyEvent.getId();
        String id = idData.getData();
        productHierarchyEvent.setId(id);
        String rawEventType = rawProductHierarchyEvent.getOperationType();
        productHierarchyEvent.setType(TYPE + "." + EventType.valueOf(rawEventType).getEventType());
        RawProductHierarchyEvent.ClusterTime clusterTime = rawProductHierarchyEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        productHierarchyEvent.setTime(time);
        if (rawEventType.equals(OP_DEL)) {
            productHierarchyEvent.setData(null);
        } else {
            ProductHierarchyNode fullProduct = mapProductHierarchy(rawProductHierarchyEvent, productHierarchyEvent);
            productHierarchyEvent.setData(fullProduct);
            productHierarchyEvent.setIdoc(rawProductHierarchyEvent.getFullDocument().getSourceTransactionId());
        }

        return productHierarchyEvent;
    }

    private ProductHierarchyNode mapProductHierarchy(final RawProductHierarchyEvent rawProductHierarchyEvent, final ProductHierarchyEvent productEvent) {

        com.marksandspencer.extractor.domain.event.ProductHierarchyNode productHierarchyNode = new com.marksandspencer.extractor.domain.event.ProductHierarchyNode();
        productHierarchyNode.setValue(rawProductHierarchyEvent.getFullDocument().getId());
        productHierarchyNode.setLevel(rawProductHierarchyEvent.getFullDocument().getLevel());
        productHierarchyNode.setDescription(rawProductHierarchyEvent.getFullDocument().getDescription());
        productHierarchyNode.setDescriptions(rawProductHierarchyEvent.getFullDocument().getDescriptions());
        productHierarchyNode.setParents(rawProductHierarchyEvent.getFullDocument().getParents());
        return productHierarchyNode;

    }


}
