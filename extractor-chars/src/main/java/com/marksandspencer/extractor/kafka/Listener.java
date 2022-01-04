package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.event.KafkaEventProcessor;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;


public class Listener {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private KafkaEventProcessor kafkaEventProcessor;

    @Value("${kafka.topic}")
    private String topic;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void consume(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
            logger.debug("STARTED: Reading message from Kafka from topic: {}", topic);
            String eventMessage = (String) record.value();
            kafkaEventProcessor.processMessage(eventMessage);
        } catch (final Exception e) {
            logger.warn("Kafka Event Message could not be processed: ", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

}
