package com.marksandspencer.producthierarchy.handler;

import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.marksandspencer.producthierarchy.controller.ProductHierarchyCharacteristicsController;
import com.marksandspencer.producthierarchy.domain.event.EventType;
import com.marksandspencer.producthierarchy.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.kafka.KafkaMessageSender;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.List;

import static java.util.Arrays.asList;
import static junit.framework.TestCase.assertNotNull;
import static junit.framework.TestCase.fail;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class NodeTaxCodeUpdateEventHandlerTest {

    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODE = "TAX-CODE";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "producthierarchy-service.dev.platform.mnscorp.net";

    private static final String RESOURCE_PATH = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    private static final String NODE_TAX_CODES_SCHEMA_JSON_PATH = "/contract/raml/responses/node-taxcode-update-event.schema.json";

    private static final String NODES_TAX_CODES_SCHEMA_JSON_URL  = ProductHierarchyCharacteristicsController.class.getResource(NODE_TAX_CODES_SCHEMA_JSON_PATH).toString();

    private static final String EVENT_NAME = "NodeTaxCodeUpdate";

    @Mock
    private KafkaMessageSender kafkaMessageSender;

    @InjectMocks
    private NodeTaxCodeUpdateEventHandler nodeTaxCodeUpdateEventHandler;


    @Test
    public void testNodeTaxCodeUpdateEventMessageAsExpected() throws Exception {

        List<NodeTaxCode> nodeTaxCodes = buildNodeAndSetHandlerValues();
        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = nodeTaxCodeUpdateEventHandler.buildNodeTaxCodeUpdateEvent(nodeTaxCodes);
        assertNotNull(nodeTaxCodeUpdateEvent.getEventId());
        assertThat(nodeTaxCodeUpdateEvent.getEventName(), is(EVENT_NAME));
        assertNotNull(nodeTaxCodeUpdateEvent.getEventTime());
        assertThat(nodeTaxCodeUpdateEvent.getEventUrl(), is(URL + RESOURCE_PATH));
        assertThat(nodeTaxCodeUpdateEvent.getEventType(), is(EventType.UPDATE.toString()));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().size(), is(1));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(0).getNodeId(), is(NODE_ID));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(0).getTaxCode(), is(TAX_CODE));

        final ProcessingReport report = ValidationJsonUtils.getJsonValidationReport(nodeTaxCodeUpdateEvent, NODES_TAX_CODES_SCHEMA_JSON_URL);
        assertTrue(report.isSuccess());

    }

    @Test
    public void testEventHandlerWhenExpectedAttributesArePassed() throws Exception {

        List<NodeTaxCode> nodeTaxCodes = buildNodeAndSetHandlerValues();
        nodeTaxCodeUpdateEventHandler.sendEventMessage(nodeTaxCodes);
        verify(kafkaMessageSender, times(1)).sendMessage(anyObject());

    }

    @Test
    public void testEventHandlerWhenExceptionIsThrown() throws Exception {
        List<NodeTaxCode> nodeTaxCodes = buildNodeAndSetHandlerValues();
        when(kafkaMessageSender.sendMessage(anyObject())).thenThrow(new Exception());

        try {
            nodeTaxCodeUpdateEventHandler.sendEventMessage(nodeTaxCodes);
            fail();
        } catch (EventMessageHandlerException e) {
            assertEquals("Error occurred while processing the update request for Nodes with TaxCodes", e.getMessage());

        }

    }

    private List<NodeTaxCode> buildNodeAndSetHandlerValues() {
        List<NodeTaxCode> nodeTaxCodes = asList(new NodeTaxCode(NODE_ID, TAX_CODE));
        setField(nodeTaxCodeUpdateEventHandler, BASE_URL, URL);

        return nodeTaxCodes;
    }

}
