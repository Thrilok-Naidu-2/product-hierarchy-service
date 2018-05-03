package com.marksandspencer.producthierarchy.kafka;

import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.domain.event.EventType;
import com.marksandspencer.producthierarchy.domain.event.NodeTaxCodeUpdateEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.junit.Test;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.springframework.kafka.test.rule.KafkaEmbedded;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static java.util.Arrays.asList;
import static org.junit.Assert.assertEquals;
import static org.springframework.test.util.ReflectionTestUtils.setField;

public class KafkaMessageSenderTest {

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static final String url = "/api/producthierarchy/v1/characteristics/nodeIdTaxCodes";

    private static KafkaProducer kafkaProducer;


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {

        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                embeddedKafka.getBrokersAsString());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class);
        props.put("acks", "all");

        kafkaProducer = new KafkaProducer<>(props);



    }

    @Test
    public void shouldSendMessage() throws Exception {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = buildNodeTaxCodeUpdateEvent();
        KafkaMessageSender kafkaMessageSender = new KafkaMessageSender(kafkaProducer);
        setField(kafkaMessageSender, "topic", "test");
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEventFromKafka = kafkaMessageSender.sendMessage(nodeTaxCodeUpdateEvent);
        assertEquals(nodeTaxCodeUpdateEvent, nodeTaxCodeUpdateEventFromKafka);
    }

    private NodeTaxCodeUpdateEvent buildNodeTaxCodeUpdateEvent() {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = new NodeTaxCodeUpdateEvent();
        nodeTaxCodeUpdateEvent.setEventId("id1");
        nodeTaxCodeUpdateEvent.setEventTime(Instant.now());
        nodeTaxCodeUpdateEvent.setEventType(EventType.UPDATE);
        nodeTaxCodeUpdateEvent.setEventMessage(asList(new NodeIdTaxCode("node1", "tax1")));
        nodeTaxCodeUpdateEvent.setEventUrl(url);
        return nodeTaxCodeUpdateEvent;
    }


}
