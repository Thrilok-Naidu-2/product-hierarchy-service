package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.factory.NodeCharacteristicsFactory;
import com.marksandspencer.producthierarchy.handler.NodeIdTaxCodeUpdateEventHandler;
import com.marksandspencer.producthierarchy.kafka.KafkaMessageSender;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyCharacteristicsServiceImpl;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static junit.framework.TestCase.fail;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class ProductHierarchyCharacteristicsServiceTest {
    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODE = "TAX-CODE";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "producthierarchy-service.dev.platform.mnscorp.net";

    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository = mock(ProductHierarchyCharacteristicsRepository.class);

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final NodeIdTaxCodeUpdateEventHandler nodeIdTaxCodeUpdateEventHandler = new NodeIdTaxCodeUpdateEventHandler(kafkaMessageSender);

    private final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.getNodeCharacteristics();

    private ProductHierarchyCharacteristicsService productHierarchyCharacteristicsService;

    @Before
    public void setup() {
        productHierarchyCharacteristicsService = new ProductHierarchyCharacteristicsServiceImpl(productHierarchyCharacteristicsRepository, nodeIdTaxCodeUpdateEventHandler);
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
    }


    @Test
    public void shouldUpdateNodeIdTaxCodes() throws Exception {

        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODE));
        setField(nodeIdTaxCodeUpdateEventHandler, BASE_URL, URL);

        productHierarchyCharacteristicsService.updateNodeIdTaxCodes(nodeIdTaxCodes);

        verify(kafkaMessageSender, times(1)).sendMessage(anyObject());

    }

    @Test
    public void shouldThrowExpectedExceptionWhenKafkaMessageSenderFail() throws Exception {
        try {
            when(kafkaMessageSender.sendMessage(anyObject())).thenThrow(new Exception());

            List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODE));
            setField(nodeIdTaxCodeUpdateEventHandler, BASE_URL, URL);

            productHierarchyCharacteristicsService.updateNodeIdTaxCodes(nodeIdTaxCodes);
            fail("Expected exception to be thrown as Kafka Message Sender fails");

            verify(kafkaMessageSender, times(1)).sendMessage(anyObject());
        } catch (EventMessageHandlerException e) {
            assertEquals("Error occurred while processing the request for NodeIds with TaxCodes update", e.getMessage());
        }
    }
}
