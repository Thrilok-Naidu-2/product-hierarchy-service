package com.marksandspencer.extractor.handler;


import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import factory.ProductHierarchyCharacteristicsFactory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class CharacteristicsKafkaMessageHandlerTest {

    private final KafkaMessageParser kafkaMessageParser = mock(KafkaMessageParser.class);

    private static final RawProductHierarchyCharacteristicsEvent RAW_PRODUCT_HIERARCHY_EVENT = ProductHierarchyCharacteristicsFactory.buildRawProductHierarchyCharacteristicsEvent();

    private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);

    private final KafkaMessageHandler kafkaMessageHandler = new KafkaMessageHandler(kafkaMessageParser, eventCreationHandler);


    @Test
    public void testIfEventHandlerIsInvoked() throws Exception {

        when(kafkaMessageParser.unmarshalProductHierarchyMessage(any())).thenReturn(RAW_PRODUCT_HIERARCHY_EVENT);
        ConsumerRecord<String, String> record = new ConsumerRecord<>("topic", 0, 123L, "key", "value");
        kafkaMessageHandler.process(record);

        verify(eventCreationHandler, times(1)).process(RAW_PRODUCT_HIERARCHY_EVENT);
    }
}
