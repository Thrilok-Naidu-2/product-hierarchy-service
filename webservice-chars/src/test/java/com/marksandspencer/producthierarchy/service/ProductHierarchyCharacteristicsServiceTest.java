package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyCharacteristicsServiceImpl;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductHierarchyCharacteristicsServiceTest {
    private static final String NODE_ID = "F8-FD";

    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository = mock(ProductHierarchyCharacteristicsRepository.class);

    private final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    private ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    @Before
    public void setup() {
        productHierarchyCharacteristicsService = new ProductHierarchyCharacteristicsServiceImpl(productHierarchyCharacteristicsRepository);
    }

    @Test
    public void shouldGetNodeCharacteristics() {
        when(productHierarchyCharacteristicsRepository.findByNodeID(NODE_ID)).thenReturn(nodeCharacteristics);

        final NodeCharacteristics nodeCharacteristics = productHierarchyCharacteristicsService.getNodeCharacteristicsByID(NODE_ID);

        assertNotNull(nodeCharacteristics);
        assertThat(nodeCharacteristics.getNodeID(), is(NODE_ID));
        assertThat(nodeCharacteristics.isStaffDiscount(), is(true));
        assertThat(nodeCharacteristics.isGiftReceipt(), is(true));
        assertThat(nodeCharacteristics.getWasteDiscountPerc(), is("75"));
        assertThat(nodeCharacteristics.getHospitalityInd(), is(HospitalityIndicator.HOSPITALITY));
    }
}
