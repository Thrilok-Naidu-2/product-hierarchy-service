package com.marksandspencer.producthierarchy.handler;

import com.marksandspencer.producthierarchy.domain.event.Event;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.domain.event.EventType;
import com.marksandspencer.producthierarchy.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Component
public class NodeTaxCodeUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    private static final String EVENT_NAME = "NodeTaxCodeUpdate";


    private final KafkaMessageSender kafkaMessageSender;

    private static final String PATH_TO_RESOURCE = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";


    @Autowired
    public NodeTaxCodeUpdateEventHandler(KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;

    }

    public void sendEventMessage(final List<NodeTaxCode> nodeTaxCodes) {

        final Event nodeTaxCodeUpdateEvent = buildNodeTaxCodeUpdateEvent(nodeTaxCodes);
        try {
            logger.debug("Sending NodeTaxUpdate Event to Kafka for Update:{}", nodeTaxCodeUpdateEvent.toString());

            kafkaMessageSender.sendMessage(nodeTaxCodeUpdateEvent);
        } catch (Exception e) {
            throw new EventMessageHandlerException("Error occurred while processing the update request for Nodes with TaxCodes", e);
        }

    }

    protected NodeTaxCodeUpdateEvent buildNodeTaxCodeUpdateEvent(final List<NodeTaxCode> nodeTaxCodes) {
        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = new NodeTaxCodeUpdateEvent();
        UUID eventId = UUID.randomUUID();
        nodeTaxCodeUpdateEvent.setEventId(eventId.toString());
        nodeTaxCodeUpdateEvent.setEventName(EVENT_NAME);
        nodeTaxCodeUpdateEvent.setEventType(EventType.UPDATE.toString());
        nodeTaxCodeUpdateEvent.setEventTime(Instant.now());

        final List<NodeTaxCodeUpdateEvent.EventMessage> eventMessages = nodeTaxCodes.stream().map(this::buildEventMessage).collect(toList());

        nodeTaxCodeUpdateEvent.setEventMessages(eventMessages);

        nodeTaxCodeUpdateEvent.setEventUrl(generateUri());

        return nodeTaxCodeUpdateEvent;
    }

    private NodeTaxCodeUpdateEvent.EventMessage buildEventMessage(final NodeTaxCode nodeTaxCode) {
        return  new NodeTaxCodeUpdateEvent.EventMessage(nodeTaxCode.getNodeId(), nodeTaxCode.getTaxCode());
    }

    private String generateUri() {
        final String url = baseUrl + PATH_TO_RESOURCE;
        return url;
    }

}
