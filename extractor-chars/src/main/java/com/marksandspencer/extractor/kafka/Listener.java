package com.marksandspencer.extractor.kafka;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.UUID;


public class Listener {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

  //  @Autowired
 //   private MessageHandler messageHandler;

    @KafkaListener(topics = "${kafka.topic}")
    public void consume(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(record.offset()));
          //  messageHandler.processMessage(record);
        } catch (final Exception e) {
            logger.error("Message could not be processed: ", e);
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
        }
    }

}
