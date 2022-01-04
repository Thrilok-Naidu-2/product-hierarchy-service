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

    /**
     * Currently we do have only one event with name  NodeTaxCodeUpdate and we may get other type of event messages and require specific Event Handlers.
     * Included the below conditional logic to check for event name(unique) and select the event handler accordingly.
     */
    public void  processMessage(final String eventMessage) throws Exception {

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode actualObj = mapper.readTree(eventMessage);
            String eventName = actualObj.get(EVENT_NAME).textValue();
            MessageHandler messageHandler = selectMessageHandler(eventName);
            if (messageHandler != null) {
                logger.debug("Started: Processing the Event Message");
                messageHandler.processMessage(eventMessage);
                logger.info("Finished: Successfully  processed the Event Message with the event name {}.", eventName);
            }
        } catch (Exception e) {
            logger.warn("Error Occurred while processing the Kafka Event message", e);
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



