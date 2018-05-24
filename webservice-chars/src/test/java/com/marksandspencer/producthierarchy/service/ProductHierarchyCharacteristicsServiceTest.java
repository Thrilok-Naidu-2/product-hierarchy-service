package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HospitalityIndicator;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.domain.StaffDiscountIndicator;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.handler.NodeTaxCodeUpdateEventHandler;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyCharacteristicsServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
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

    @Before
    public void setup() {
        productHierarchyCharacteristicsService = new ProductHierarchyCharacteristicsServiceImpl(productHierarchyCharacteristicsRepository, nodeTaxCodeUpdateEventHandler);
    }

    @Test
    public void shouldGetNodeCharacteristics() {
        when(productHierarchyCharacteristicsRepository.findByNodeID(NODE_ID)).thenReturn(nodeCharacteristics);

        final NodeCharacteristics nodeCharacteristics = productHierarchyCharacteristicsService.getNodeCharacteristicsByID(NODE_ID);

        assertNotNull(nodeCharacteristics);
        assertThat(nodeCharacteristics.getNodeID(), is(NODE_ID));
        assertThat(nodeCharacteristics.getStaffDiscount(), is(StaffDiscountIndicator.M));
        assertThat(nodeCharacteristics.isGiftReceipt(), is(true));
        assertThat(nodeCharacteristics.getWasteDiscountPerc(), is("75"));
        assertThat(nodeCharacteristics.getHospitalityInd(), is(HospitalityIndicator.HOSPITALITY));
        assertThat(nodeCharacteristics.getReportSeqNr(), is(REPORT_SEQUENCE_NUMBER));
    }

    @Test
    public void shouldUpdateNodeTaxCodes() throws Exception {

        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODE));
        List<String> nodeIds = nodeTaxCodes.stream().map(nodeTaxCode -> nodeTaxCode.getNodeId()).collect(Collectors.toList());

        MessageResponse messageResponse = productHierarchyCharacteristicsService.updateNodeTaxCodes(nodeTaxCodes);

        verify(nodeTaxCodeUpdateEventHandler, times(1)).sendEventMessage(nodeTaxCodes);
        assertThat(messageResponse.getMessage(), is("The Node Ids: " +  Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update"));

    }

}
