package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.handler.NodeTaxCodeUpdateEventHandler;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyCharacteristicsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductHierarchyCharacteristicsServiceTest {
    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODE = "TAX-CODE";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "producthierarchy-service.dev.platform.mnscorp.net";

    private static final String REPORT_SEQUENCE_NUMBER = "YN";

    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository = mock(ProductHierarchyCharacteristicsRepository.class);

    @Mock
    private NodeTaxCodeUpdateEventHandler nodeTaxCodeUpdateEventHandler;

    @InjectMocks
    private ProductHierarchyCharacteristicsServiceImpl productHierarchyCharacteristicsService;

    private final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    @BeforeEach
    public void setup() {
        productHierarchyCharacteristicsService = new ProductHierarchyCharacteristicsServiceImpl(productHierarchyCharacteristicsRepository, nodeTaxCodeUpdateEventHandler);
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

    @Test
    public void shouldUpdateNodeTaxCodes() throws Exception {

        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODE));
        List<String> nodeIds = nodeTaxCodes.stream().map(nodeTaxCode -> nodeTaxCode.getNodeId()).collect(Collectors.toList());

        MessageResponse messageResponse = productHierarchyCharacteristicsService.updateNodeTaxCodes(nodeTaxCodes);

        verify(nodeTaxCodeUpdateEventHandler, times(1)).sendEventMessage(nodeTaxCodes);
        assertEquals(messageResponse.getMessage(), "The Node Ids: " +  Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update");
    }

}
