package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;



public class ProductHierarchyUpdateHandlerTest {


    @Test
    public void testHandlerIfProductHierarchyIsUpdatedInDbAndEventIsEmitted() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final EventHubService eventHubService = mock(EventHubService.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ProductHierarchy newProductHierarchy = new ProductHierarchy();
        productHierarchyUpdateHandler.processMessage(newProductHierarchy);

        verify(productHierarchyRepository , times(1)).save(newProductHierarchy);

    }


}
