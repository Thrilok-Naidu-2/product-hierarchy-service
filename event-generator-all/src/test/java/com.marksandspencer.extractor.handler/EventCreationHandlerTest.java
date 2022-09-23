package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductHierarchyEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import factory.ProductHierarchyFactory;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class EventCreationHandlerTest {

    private static final RawProductHierarchyEvent RAW_PRODUCT_HIERARCHY_EVENT = ProductHierarchyFactory.buildRawProductHierarchyEvent();

    private static final ProductHierarchyEvent PRODUCT_EVENT = ProductHierarchyFactory.buildProductHierarchyEvent();

    private static final String DEFAULT_PRODUCT_HIERARCHY_ID = "F2-FD";

    private static final String ID = "82601BFF15000000012B022C0100296E5A1004A786A4820A3A45FA80AB361B7E5B5AD3463C5F6964003C303030303030303030303630313934393136000004";

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    @Test
    public void testIfProductEventIsBuiltFromRawEvent() throws Exception {
        eventCreationHandler.process(RAW_PRODUCT_HIERARCHY_EVENT);
        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testIfEventAttributesAreValid() {

        final ProductHierarchyEvent productHierarchyEvent = eventCreationHandler.buildEvent(RAW_PRODUCT_HIERARCHY_EVENT);
        assertEquals(ID, productHierarchyEvent.getId());
        assertNotNull(productHierarchyEvent.getData());
        assertEquals(DEFAULT_PRODUCT_HIERARCHY_ID, productHierarchyEvent.getData().getValue());
    }


}
