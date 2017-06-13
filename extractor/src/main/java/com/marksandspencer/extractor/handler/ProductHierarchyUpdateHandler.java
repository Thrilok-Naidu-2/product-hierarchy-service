package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;

import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.ProductHierarchyUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ProductHierarchyUpdateHandler {

    private static final String UPDATE_EVENT_TYPE = "ProductHierarchy update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private EventHubService eventHubService;


    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public static final String pathToResource = "/api/products/";

    public static final String version = "v1/";

    public void processMessage(final ProductHierarchy productHierarchy) {
        productHierarchyRepository.save(productHierarchy);
        System.out.println("content of repo is ************ " + productHierarchyRepository.findAll().toString());
        final ProductHierarchyUpdateEvent event = buildUpdateEvent(productHierarchy);
        emitUpdateEvent(event);

    }


    public ProductHierarchyUpdateEvent buildUpdateEvent(final ProductHierarchy productHierarchy) {
        final ProductHierarchyUpdateEvent event = new ProductHierarchyUpdateEvent();
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);

        final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        eventMetaData.setChildHierNode(productHierarchy.getValue());
        final Map changedAttributes = new HashMap();


        event.setUrl(generateUri(productHierarchy));
        event.setEventHash(generateEventHash(changedAttributes));
        return event;

    }

    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateEventHash(final Map changedAttributes) {
        return Integer.toHexString(changedAttributes.hashCode() % Integer.MAX_VALUE);

    }

    public void emitUpdateEvent(final ProductHierarchyUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        try {

            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));

            final String eventString = mapper.writeValueAsString(objectNode);
            eventHubService.sendEvent(eventString);


        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private String generateUri(final ProductHierarchy productHierarchy) {
        final String apiKey = baseUrl + pathToResource + version + productHierarchy.getValue();
        return apiKey;
    }


    public ProductHierarchyRepository getProductHierarchyRepository() {
        return productHierarchyRepository;
    }
    
    public void setProductHierarchyRepository(final ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    public EventHubService getEventHubService() {
        return eventHubService;
    }

    public void setEventHubService(final EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }


    public void deleteOldProductHierachy(final ProductHierarchy productHierarchy) {
        productHierarchyRepository.delete(productHierarchy);
        final ProductHierarchyUpdateEvent event = buildUpdateEvent(productHierarchy);
        // emitUpdateEvent(event);  TODO - reinstate this
    }
}

