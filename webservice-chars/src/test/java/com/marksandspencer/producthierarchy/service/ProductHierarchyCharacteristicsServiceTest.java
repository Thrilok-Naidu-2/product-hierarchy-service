package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyCharacteristicsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductHierarchyCharacteristicsServiceTest {
    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODE = "TAX-CODE";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "producthierarchy-service.dev.platform.mnscorp.net";

    private static final String REPORT_SEQUENCE_NUMBER = "YN";

    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository = mock(ProductHierarchyCharacteristicsRepository.class);

    @InjectMocks
    private ProductHierarchyCharacteristicsServiceImpl productHierarchyCharacteristicsService;

    private final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    @BeforeEach
    public void setup() {
        productHierarchyCharacteristicsService = new ProductHierarchyCharacteristicsServiceImpl(productHierarchyCharacteristicsRepository);
    }

    @Test
    public void shouldGetNodeCharacteristics() {
        when(productHierarchyCharacteristicsRepository.findByNodeID(NODE_ID)).thenReturn(nodeCharacteristics);

        final NodeCharacteristics nodeCharacteristics = productHierarchyCharacteristicsService.getNodeCharacteristicsByID(NODE_ID);

        assertNotNull(nodeCharacteristics);
        assertEquals(nodeCharacteristics.getNodeID(), NODE_ID);
        assertEquals(nodeCharacteristics.getStaffDiscount(), "Z");
        assertEquals(nodeCharacteristics.isGiftReceipt(), true);
        assertEquals(nodeCharacteristics.getWasteDiscountPerc(), "75");
        assertEquals(nodeCharacteristics.getHospitalityInd(), HospitalityIndicator.HOSPITALITY);
        assertEquals(nodeCharacteristics.getReportSeqNr(), REPORT_SEQUENCE_NUMBER);
    }

}
