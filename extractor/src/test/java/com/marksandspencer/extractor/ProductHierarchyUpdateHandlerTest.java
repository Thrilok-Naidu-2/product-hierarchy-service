package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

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
    public void testHandlerIfProductHierarchyIsUpdatedInDbAndEventIsEmitted() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setEventHubService(eventHubService);
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy newProductHierarchy = new ProductHierarchy();
        ReflectionTestUtils.setField(productHierarchyUpdateHandler , BASE_URL , URL);
        productHierarchyUpdateHandler.processMessage(newProductHierarchy);

        verify(productHierarchyRepository , times(1)).save(newProductHierarchy);
        verify(eventHubService , times(1)).sendEvent(anyString());

    }


}
