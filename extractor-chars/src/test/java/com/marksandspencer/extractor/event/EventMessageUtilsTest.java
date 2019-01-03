package com.marksandspencer.extractor.event;

import com.marksandspencer.extractor.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.extractor.handler.event.EventMessageUtils;

import org.junit.jupiter.api.Test;
import util.EventUtils;

import java.io.IOException;
import java.time.Instant;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.assertNull;


public class EventMessageUtilsTest {

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_INVALID = "i0160_node_tax_code_event_message_invalid.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE = "i0160_node_tax_code_event_message.json";

    @Test
    public void shouldCovertJsonToObjectWithExpectedValues() throws IOException {

        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE);
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = (NodeTaxCodeUpdateEvent) EventMessageUtils.getEventObjectFromJsonMessage(eventMessage, NodeTaxCodeUpdateEvent.class);
        assertThat(nodeTaxCodeUpdateEvent.getEventId(), is("5a1e53d5-ad86-48f8-9f4e-ba4049d30cc9"));
        assertThat(nodeTaxCodeUpdateEvent.getEventName(), is("NodeTaxCodeUpdate"));
        assertThat(nodeTaxCodeUpdateEvent.getEventType(), is("UPDATE"));
        assertThat(nodeTaxCodeUpdateEvent.getEventUrl(), is("producthierarchy-service-local.dev.platform.mnscorp.net/api/producthierarchy/v1/characteristics/nodeTaxCodes"));
        assertThat(nodeTaxCodeUpdateEvent.getEventTime(), is(Instant.parse("2018-05-10T12:31:16.732Z")));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().size(), is(4));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(0).getNodeId(), is("G5-T07"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(0).getTaxCode(), is("2"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(1).getNodeId(), is("G5-T11"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(1).getTaxCode(), is("3"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(2).getNodeId(), is("G5-T12"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(2).getTaxCode(), is("4"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(3).getNodeId(), is("G5-T99"));
        assertThat(nodeTaxCodeUpdateEvent.getEventMessages().get(3).getTaxCode(), is("5"));
    }

    @Test
    public void shouldCovertJsonToObjectWithNullValues() throws IOException {

        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE_INVALID);
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = (NodeTaxCodeUpdateEvent) EventMessageUtils.getEventObjectFromJsonMessage(eventMessage, NodeTaxCodeUpdateEvent.class);
        assertNull(nodeTaxCodeUpdateEvent.getEventId());
        assertNull(nodeTaxCodeUpdateEvent.getEventName());
        assertNull(nodeTaxCodeUpdateEvent.getEventType());
        assertNull(nodeTaxCodeUpdateEvent.getEventUrl());
        assertNull(nodeTaxCodeUpdateEvent.getEventTime());
        assertNull(nodeTaxCodeUpdateEvent.getEventMessages());
    }
}
