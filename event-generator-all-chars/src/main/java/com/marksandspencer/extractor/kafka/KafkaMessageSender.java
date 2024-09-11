package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, ProductHierarchyCharacteristicsEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(final KafkaTemplate<String, ProductHierarchyCharacteristicsEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public ProductHierarchyCharacteristicsEvent sendMessage(final ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent) throws Exception {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", productHierarchyCharacteristicsEvent.getId(), topic);
            ProducerRecord<String, ProductHierarchyCharacteristicsEvent> producerRecord = new ProducerRecord<>(topic, productHierarchyCharacteristicsEvent);
            Future<SendResult<String, ProductHierarchyCharacteristicsEvent>> record = kafkaTemplate.send(producerRecord);
            SendResult<String, ProductHierarchyCharacteristicsEvent> messageMetaData = record.get();
            RecordMetadata metadata = record.get().getRecordMetadata();
            logger.info("Recording partition: {}, offset: {} , topic: {}",  metadata.partition(), metadata.offset(), metadata.topic());
            kafkaTemplate.flush();
        } catch (Exception exception) {
            logger.error("Kafka processing failed: " + exception.getMessage());
            throw exception;
        }
        return productHierarchyCharacteristicsEvent;
    }
}
