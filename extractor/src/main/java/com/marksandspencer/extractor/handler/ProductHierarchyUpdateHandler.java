package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;

import com.marksandspencer.extractor.domain.event.ProductHierarchyUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class ProductHierarchyUpdateHandler {

    private static final String UPDATE_EVENT_TYPE = "ProductHierarchy update";

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private EventHubService eventHubService;


    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public static final String pathToResource = "/api/producthierarchy/";

    public static final String version = "v1/";

    public static final String nodes = "nodes/";

    public void processMessage(final ProductHierarchy productHierarchy) {
        productHierarchyRepository.save(productHierarchy);
    }


    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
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

    public void deleteOldProductHierachy(final String productHierarchyId) {
        productHierarchyRepository.delete(productHierarchyId);
    }
}

