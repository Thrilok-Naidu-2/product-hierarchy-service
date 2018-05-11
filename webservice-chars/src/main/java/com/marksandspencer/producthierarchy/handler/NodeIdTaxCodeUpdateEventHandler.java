package com.marksandspencer.producthierarchy.handler;

import com.marksandspencer.producthierarchy.domain.event.Event;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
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
public class NodeIdTaxCodeUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    private static final String EVENT_NAME = "NodeTaxCodeUpdate";


    private final KafkaMessageSender kafkaMessageSender;

    private static final String pathToResource = "/api/producthierarchy/v1/characteristics/nodeIdTaxCodes";


    @Autowired
    public NodeIdTaxCodeUpdateEventHandler(KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;

    }

    public void sendEventMessage(final List<NodeIdTaxCode> nodeIdTaxCodes) {

        final Event nodeTaxCodeUpdateEvent = buildNodeIdTaxCodeUpdateEvent(nodeIdTaxCodes);
        try {
            kafkaMessageSender.sendMessage(nodeTaxCodeUpdateEvent);


        } catch (Exception e) {
            throw new EventMessageHandlerException("Error occurred while processing the request for NodeIds with TaxCodes update", e);
        }

    }

    protected NodeTaxCodeUpdateEvent buildNodeIdTaxCodeUpdateEvent(final List<NodeIdTaxCode> nodeIdTaxCodes) {
        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = new NodeTaxCodeUpdateEvent();
        UUID eventId = UUID.randomUUID();
        nodeTaxCodeUpdateEvent.setEventId(eventId.toString());
        nodeTaxCodeUpdateEvent.setEventName(EVENT_NAME);
        nodeTaxCodeUpdateEvent.setEventType(EventType.UPDATE.toString());
        nodeTaxCodeUpdateEvent.setEventTime(Instant.now());

        final List<NodeTaxCodeUpdateEvent.EventMessage> eventMessages = nodeIdTaxCodes.stream().map(this::buildEventMessage).collect(toList());

        nodeTaxCodeUpdateEvent.setEventMessages(eventMessages);

        nodeTaxCodeUpdateEvent.setEventUrl(generateUri());

        return nodeTaxCodeUpdateEvent;
    }

    private NodeTaxCodeUpdateEvent.EventMessage buildEventMessage(final NodeIdTaxCode nodeIdTaxCode) {
        return  new NodeTaxCodeUpdateEvent.EventMessage(nodeIdTaxCode.getNodeId(), nodeIdTaxCode.getTaxCode());
    }

    private String generateEventTime() {
        final long timeInMillis = System.currentTimeMillis();
        return Long.toString(timeInMillis);
    }

    private String generateUri() {
        final String url = baseUrl + pathToResource;
        return url;
    }


}
