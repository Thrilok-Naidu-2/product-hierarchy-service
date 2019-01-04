package com.marksandspencer.producthierarchy.kafka;

import com.marksandspencer.producthierarchy.domain.event.Event;
import com.marksandspencer.producthierarchy.domain.event.EventType;
import com.marksandspencer.producthierarchy.domain.event.NodeTaxCodeUpdateEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Instant;
import java.util.concurrent.Future;

import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;


@ExtendWith(MockitoExtension.class)
public class KafkaMessageSenderTest {

    @Mock
    private KafkaProducer kafkaProducer;

    @InjectMocks
    private KafkaMessageSender kafkaMessageSender;

    private static final String EVENT_URL = "/api/producthierarchy/v1/characteristics/nodeTaxCodes";

    @Test
    public void shouldSendMessage() throws Exception {
        final Event event = buildNodeTaxCodeUpdateEvent();
        Future<RecordMetadata> record = mock(Future.class);
        RecordMetadata metadata = new RecordMetadata(new TopicPartition("test", 0), 1L, 1L, 1L, 1L, 1, 1);
        setField(kafkaMessageSender, "topic", "test");
        when(kafkaProducer.send(new ProducerRecord("test", event))).thenReturn(record);
        when(record.get()).thenReturn(metadata);
        Event eventFromKafka = kafkaMessageSender.sendMessage(event);
        assertEquals(event, eventFromKafka);
    }

    private NodeTaxCodeUpdateEvent buildNodeTaxCodeUpdateEvent() {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = new NodeTaxCodeUpdateEvent();
        nodeTaxCodeUpdateEvent.setEventId("id1");
        nodeTaxCodeUpdateEvent.setEventTime(Instant.now());
        nodeTaxCodeUpdateEvent.setEventType(EventType.UPDATE.toString());
        nodeTaxCodeUpdateEvent.setEventMessages(asList(new NodeTaxCodeUpdateEvent.EventMessage("node1", "tax1")));
        nodeTaxCodeUpdateEvent.setEventUrl(EVENT_URL);
        return nodeTaxCodeUpdateEvent;
    }

}