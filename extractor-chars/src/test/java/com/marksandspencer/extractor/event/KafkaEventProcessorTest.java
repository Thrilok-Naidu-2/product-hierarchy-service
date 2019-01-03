package com.marksandspencer.extractor.event;

import com.marksandspencer.extractor.exception.EventMessageHandlerException;
import com.marksandspencer.extractor.handler.event.KafkaEventProcessor;
import com.marksandspencer.extractor.handler.event.NodeTaxCodeEventMessageHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import util.EventUtils;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class KafkaEventProcessorTest {

    @Mock
    private NodeTaxCodeEventMessageHandler nodeTaxCodeEventMessageHandler;

    @InjectMocks
    private KafkaEventProcessor kafkaEventProcessor;

    private static final String NODE_TAX_CODE_EVENT_MESSAGE = "i0160_node_tax_code_event_message.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_INVALID = "i0160_node_tax_code_invalid_event_message.json";

    @Test
    public void shouldCallNodeTaxCodeEventMessageHandler() throws Exception {
        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE);
        kafkaEventProcessor.processMessage(eventMessage);
        verify(nodeTaxCodeEventMessageHandler, times(1)).processMessage(eventMessage);
    }

    @Test
    public void shouldNotCallNodeTaxCodeEventMessageHandler() throws Exception {
        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE_INVALID);
        try {
            kafkaEventProcessor.processMessage(eventMessage);
            fail();
        } catch (EventMessageHandlerException e) {
            assertThat(e.getMessage(), is("UnExpected EventName: 'invalid' and could not be processed further for update"));
        }

    }


}
