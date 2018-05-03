package com.marksandspencer.producthierarchy.handler;

import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.domain.event.EventType;
import com.marksandspencer.producthierarchy.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.producthierarchy.exception.EventMessageHandlerException;
import com.marksandspencer.producthierarchy.kafka.KafkaMessageSender;
import org.junit.Test;

import java.util.List;

import static java.util.Arrays.asList;
import static junit.framework.TestCase.assertNotNull;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class NodeIdTaxCodeUpdateEventHandlerTest {

    private static final String NODE_ID = "F8-FD";

    private static final String TAX_CODE = "TAX-CODE";

    private static final String BASE_URL = "baseUrl";

    private static final String URL = "producthierarchy-service.dev.platform.mnscorp.net";

    private static final String pathToResource = "/api/producthierarchy/v1/characteristics/nodeIdTaxCodes";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final NodeIdTaxCodeUpdateEventHandler nodeIdTaxCodeUpdateEventHandler = new NodeIdTaxCodeUpdateEventHandler(kafkaMessageSender);


    @Test
    public void testNodeTaxCodeUpdateEventMessageAsExpected() {

        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODE));
        setField(nodeIdTaxCodeUpdateEventHandler, BASE_URL, URL);
        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = nodeIdTaxCodeUpdateEventHandler.buildNodeIdTaxCodeUpdateEvent(nodeIdTaxCodes);
        assertNotNull(nodeTaxCodeUpdateEvent.getEventId());
        assertNotNull(nodeTaxCodeUpdateEvent.getEventTime());
        assertThat(nodeTaxCodeUpdateEvent.getEventUrl(), is(URL + pathToResource));
        assertThat(nodeTaxCodeUpdateEvent.getEventType(), is(EventType.UPDATE));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessage(), is(nodeIdTaxCodes));

    }

    @Test
    public void testEventHandlerWhenExpectedAttributesArePassed() throws Exception {

        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODE));
        setField(nodeIdTaxCodeUpdateEventHandler, BASE_URL, URL);
        nodeIdTaxCodeUpdateEventHandler.sentEventMessage(nodeIdTaxCodes);
        verify(kafkaMessageSender, times(1)).sendMessage(anyObject());

    }

    @Test(expected = EventMessageHandlerException.class)
    public void testEventHandlerWhenExceptionisThrown() throws Exception {

        when(kafkaMessageSender.sendMessage(anyObject())).thenThrow(new Exception());
        List<NodeIdTaxCode> nodeIdTaxCodes = asList(new NodeIdTaxCode(NODE_ID, TAX_CODE));
        setField(nodeIdTaxCodeUpdateEventHandler, BASE_URL, URL);
        nodeIdTaxCodeUpdateEventHandler.sentEventMessage(nodeIdTaxCodes);

    }
}
