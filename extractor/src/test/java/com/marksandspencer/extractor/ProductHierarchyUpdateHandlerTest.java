package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.event.ProductHierarchyUpdateEvent;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static junit.framework.TestCase.assertEquals;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;



public class ProductHierarchyUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "ProductHierarchy update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "location-service.devk8s.mnsdigital.io";

    @Test
    public void testHandlerIfProductHierarchyIsUpdatedInDb() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy existingProduct = ProductHierarchyFactory.getProduct_001();
        final ProductHierarchy newProduct = ProductHierarchyFactory.getProduct_001_Changed();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler , BASE_URL , URL);
        productHierarchyUpdateHandler.processMessage(newProduct);

        verify(productHierarchyRepository , times(1)).save(newProduct);

    }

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
        productHierarchyUpdateHandler.processMessage(newProduct);

        verify(eventHubService , times(1)).sendEvent(anyString());

    }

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
        final ProductHierarchyUpdateEvent event = productHierarchyUpdateHandler.buildUpdateEvent(existingProductHierarchy);

        assertEquals("Event Type should be "
                + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE , event.getEventType());
    }

}
