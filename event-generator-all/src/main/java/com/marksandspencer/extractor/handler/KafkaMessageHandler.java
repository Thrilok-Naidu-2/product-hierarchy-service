package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.ProductHierarchyNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {
    private KafkaMessageParser kafkaMessageParser;

    private EventCreationHandler eventCreationHandler;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String OP_DEL = "delete";


    @Autowired
    public KafkaMessageHandler(final KafkaMessageParser kafkaMessageParser, EventCreationHandler eventCreationHandler) {
        this.kafkaMessageParser = kafkaMessageParser;
        this.eventCreationHandler = eventCreationHandler;
    }

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            RawProductHierarchyEvent rawProductHierarchyEvent = kafkaMessageParser.unmarshalProductHierarchyMessage(record);
            logger.info("Message Parsed successfully.");
            process(rawProductHierarchyEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final RawProductHierarchyEvent message) {
        ProductHierarchyNode productHierarchyNode = message.getFullDocument();
        logWithEventId(message);
        logWithProducHierarchyId(message);
        eventCreationHandler.process(message);
    }


    private void logWithEventId(final RawProductHierarchyEvent message) {
        RawProductHierarchyEvent.IdData idData = message.getId();
        String data = idData.getData();
        MDC.put("eventId", data);

    }

    private void logWithProducHierarchyId(final RawProductHierarchyEvent message) {
        String productHierarchyId = message.getDocumentKey().getId();
        MDC.put("productHierarchyId", productHierarchyId);
    }
}
