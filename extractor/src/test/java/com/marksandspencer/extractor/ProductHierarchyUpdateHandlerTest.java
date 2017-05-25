package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.event.ProductHierarchyUpdateEvent;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;



public class ProductHierarchyUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "Product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "location-service.devk8s.mnsdigital.io";

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProduct = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProduct = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler , BASE_URL , URL);
        productHierarchyUpdateHandler.processMessage(newProduct, existingProduct);

        verify(productHierarchyRepository , times(1)).save(newProduct);


    }

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProduct = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProduct = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler, BASE_URL, URL);
        productHierarchyUpdateHandler.processMessage(newProduct, existingProduct);

        verify(eventHubService , times(1)).sendEvent(anyString());

    }

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        final ProductHierarchyRepository ProductHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productUpdateHandler = new ProductHierarchyUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductHierarchyRepository(ProductHierarchyRepository);

        final ProductHierarchy existingProduct = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProduct = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        productUpdateHandler.processMessage(existingProduct, existingProduct);

        verify(eventHubService , never()).sendEvent(anyString());

    }

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfEventHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productUpdateHandler = new ProductHierarchyUpdateHandler();
        productUpdateHandler.setEventHubService(eventHubService);
        productUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProductHierarchy = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProductHierarchy = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productUpdateHandler, BASE_URL, URL);
        final ProductHierarchyUpdateEvent event = productUpdateHandler.buildUpdateEvent(existingProductHierarchy, newProductHierarchy);
        assertNotNull(event.getEventHash());
        assertNotNull(event.getEventMetaData());
        assertNotNull(event.getEventTime());
        assertNotNull(event.getEventType());
        assertNotNull(event.getUrl());
        assertNotNull(event.getEventMetaData().getEventMessage());
        assertNotNull(event.getEventMetaData().getProductId());
        assertNotNull(event.getEventMetaData().getChangedAttributes());

    }

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfEventAttributesAreValidWhenTheProductIsChanged() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProductHierarchy = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProductHierarchy = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler, BASE_URL, URL);
        final ProductHierarchyUpdateEvent event = productHierarchyUpdateHandler.buildUpdateEvent(existingProductHierarchy, newProductHierarchy);

        assertEquals("Event Type should be "
                + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
        assertEquals("EventMessage is not valid"
                + UPDATE_EVENT_MESSAGE , UPDATE_EVENT_MESSAGE , event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);

    }

    @Ignore //TODO copied tests need fixing
    @Test
    public void testHandlerIfEventMetaDataHasValidChangeAttributesWhenTheProductIsChanged() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProduct = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProduct = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler, BASE_URL, URL);
        final ProductHierarchyUpdateEvent event = productHierarchyUpdateHandler.buildUpdateEvent(existingProduct, newProduct);

        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("articleDescription") || changedAttributes.containsKey("createdOn"));


    }

}
