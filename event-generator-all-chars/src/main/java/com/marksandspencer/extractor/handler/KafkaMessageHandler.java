package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.ProductHierarchyCharacteristicsNode;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyCharacteristicsEvent;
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
            RawProductHierarchyCharacteristicsEvent rawProductHierarchyEvent = kafkaMessageParser.unmarshalProductHierarchyMessage(record);
            logger.info("Message Parsed successfully.");
            process(rawProductHierarchyEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    public void process(final RawProductHierarchyCharacteristicsEvent message) {
        ProductHierarchyCharacteristicsNode productHierarchyNode = message.getFullDocument();
        logWithEventId(message);
        logWithProducHierarchyId(message);
        eventCreationHandler.process(message);
    }


    private void logWithEventId(final RawProductHierarchyCharacteristicsEvent message) {
        RawProductHierarchyCharacteristicsEvent.IdData idData = message.getId();
        String data = idData.getData();
        MDC.put("eventId", data);

    }

    private void logWithProducHierarchyId(final RawProductHierarchyCharacteristicsEvent message) {
        String productHierarchyId = message.getDocumentKey().getId();
        MDC.put("productHierarchyId", productHierarchyId);
    }
}
