package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void unmarshal(final ConsumerRecord<?, ?> record) throws Exception {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            //logger.info("Reading message from Kafka");

            ObjectMapper mapper = new ObjectMapper();
            JsonNode actualObj = mapper.readTree((String) record.value());
            String eventName = actualObj.get("eventName").textValue();
            //logger.info("Message successfully read from Kafka");
            //  return nodeTaxCodeUpdateEventMessage;
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid Json Message.", e);
            throw e;
        }
    }


    /*public Event unmarshal(final String jsonMessage) throws Exception{

        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(jsonMessage, NodeTaxCodeUpdateEventMessage.class);
    }*/

}
