package com.marksandspencer.producthierarchy.handler;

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

@Component
public class NodeIdTaxCodeUpdateEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;


    private final KafkaMessageSender kafkaMessageSender;

    private static final String pathToResource = "/api/producthierarchy/v1/characteristics/nodeIdTaxCodes";


    @Autowired
    public NodeIdTaxCodeUpdateEventHandler(KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;

    }

    public void sentEventMessage(final List<NodeIdTaxCode> nodeIdTaxCodes) {

        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = buildNodeIdTaxCodeUpdateEvent(nodeIdTaxCodes);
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
        nodeTaxCodeUpdateEvent.setEventType(EventType.UPDATE);
        nodeTaxCodeUpdateEvent.setEventTime(Instant.now());
        nodeTaxCodeUpdateEvent.setEventMessage(nodeIdTaxCodes);

        nodeTaxCodeUpdateEvent.setEventUrl(generateUri());

        return nodeTaxCodeUpdateEvent;
    }

    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateUri() {
        final String url = baseUrl + pathToResource;
        return url;
    }



}
