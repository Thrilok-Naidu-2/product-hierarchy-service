package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import org.junit.Test;

import java.util.ArrayList;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;



public class ProductHierarchyUpdateHandlerTest {


    @Test
    public void testHandlerIfProductHierarchyIsUpdatedInDbAndEventIsEmitted() throws Exception {
        final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);
        final ProductHierarchyUpdateHandler productHierarchyUpdateHandler = new ProductHierarchyUpdateHandler();
        productHierarchyUpdateHandler.setProductHierarchyRepository(productHierarchyRepository);

        final ArrayList<ProductHierarchy> newProductHierarchyList = new ArrayList<>();
        newProductHierarchyList.add(new ProductHierarchy());
        newProductHierarchyList.add(new ProductHierarchy());
        productHierarchyUpdateHandler.processMessage(newProductHierarchyList);

        verify(productHierarchyRepository , times(2)).save(new ProductHierarchy());

    }


}
