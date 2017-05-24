package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;

//import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.ProductHierarchyUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;

import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 18/04/2017.
 */

@Component
public class ProductHierarchyUpdateHandler {

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Autowired
    private ProductHierarchyRepository productRepository;

    @Autowired
    private EventHubService eventHubService;


    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public static final String pathToResource = "/api/products/";

    public static final String version = "v1/";

    public void processMessage(final ProductHierarchy productHierarchy, final ProductHierarchy existingProductHierarchy) {
        productRepository.save(productHierarchy);
        final ProductHierarchyUpdateEvent event = buildUpdateEvent(productHierarchy, existingProductHierarchy);
        if (event.getEventMetaData() != null
                && event.getEventMetaData().getChangedAttributes() != null
                && event.getEventMetaData().getChangedAttributes().size() > 0) {
            emitUpdateEvent(event);
        }

    }

    private Diff findDelta(final ProductHierarchy productHierarchy, final ProductHierarchy existingProductHierarchy) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingProductHierarchy, productHierarchy);
        return diff;
    }

    public ProductHierarchyUpdateEvent buildUpdateEvent(final ProductHierarchy productHierarchy , final ProductHierarchy existingProductHierarchy) {
        final ProductHierarchyUpdateEvent event = new ProductHierarchyUpdateEvent();
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);

        //TODO - add logic for productHierarchy
        /*final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        eventMetaData.setProductId(product.getArticleNo());
        final Map changedAttributes = new HashMap();

        final Diff diff = findDelta(product, existingProductHierarchy);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
            }
        }

        eventMetaData.setChangedAttributes(changedAttributes);
        event.setUrl(generateUri(product));
        event.setEventHash(generateEventHash(changedAttributes));
        event.setEventMetaData(eventMetaData);*/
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
        final String apiKey = baseUrl + pathToResource + version + productHierarchy.getChildNode().getNodeValue();
        return apiKey;
    }


    public ProductHierarchyRepository getProductRepository() {
        return productRepository;
    }

    //TODO - do injection throiugh constructor
    public void setProductRepository(final ProductHierarchyRepository productRepository) {
        this.productRepository = productRepository;
    }

    public EventHubService getEventHubService() {
        return eventHubService;
    }

    //TODO - do injection throiugh constructor
    public void setEventHubService(final EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }



}

