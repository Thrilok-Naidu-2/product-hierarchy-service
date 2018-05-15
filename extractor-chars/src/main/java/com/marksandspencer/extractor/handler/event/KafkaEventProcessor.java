package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.exception.EventMessageHandlerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class KafkaEventProcessor {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String EVENT_NAME = "eventName";

    private static final String NODE_TAX_CODE_UPDATE_EVENT_NAME = "NodeTaxCodeUpdate";

    private final NodeTaxCodeEventMessageHandler nodeTaxCodeEventMessageHandler;

    @Autowired
    public KafkaEventProcessor(final NodeTaxCodeEventMessageHandler nodeTaxCodeEventMessageHandler) {
        this. nodeTaxCodeEventMessageHandler = nodeTaxCodeEventMessageHandler;
    }


    public void  processMessage(final String eventMessage) throws Exception {
        logger.info("STARTED: Reading message from Kafka for Product Hierarchy Characteristics.");
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode actualObj = mapper.readTree(eventMessage);
            String eventName = actualObj.get(EVENT_NAME).textValue();
            MessageHandler messageHandler = selectMessageHandler(eventName);
            if (messageHandler != null) {
                logger.info("Processing event Message");
                messageHandler.processMessage(eventMessage);
                logger.info("Finished: Successfully  processed the Event Message.");
            }
        } catch (Exception e) {
            logger.error("Error Occurred while processing the Kafka Event message", e);
            throw e;

        }
    }

    private MessageHandler selectMessageHandler(final String eventName) {
        if (eventName.equals(NODE_TAX_CODE_UPDATE_EVENT_NAME)) {
            return nodeTaxCodeEventMessageHandler;
        } else {
            throw new EventMessageHandlerException("UnExpected EventName: '" + eventName + "' and could not be processed further for update");
        }
    }

}



