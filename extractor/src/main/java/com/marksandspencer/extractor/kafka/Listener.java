package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;


import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

public class Listener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductHierarchyRepository repository;

    @Autowired
    private ProductHierarchyUpdateHandler productHierarchyUpdateHandler;

    @Autowired
    private I0160Parser i0160Parser;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        try {
            I0160Message i0160Message = null;
            try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", record.offset());
            logger.info("Reading message from Kafka ");
            i0160Message = (I0160Message) FileUtils.convertXmlStringToObject((String) record.value(), I0160Message.class);
                logger.info("Message successfully read from Kafka ");
            } catch (Exception e) {
                logger.info("Message unsuccessfully read from Kafka ");
                logger.info(e.getMessage());
            }

            String messageId = "";
            if (i0160Message != null && i0160Message.getHeader() != null) {
                messageId = i0160Message.getHeader().getMessageId();
                MDC.put("messageId", messageId);
                logger.info("Parsing message ");
            } else {
                logger.info("Parsing message. No messageId found");
            }

             List<ProductHierarchy> productHierarchyList = null;
            try {
                productHierarchyList = i0160Parser.parse(i0160Message);
                logger.info("Successfully parsed record ");
            } catch (Exception e) {
                logger.info("Unsuccessfully parsed record ");
                logger.info(e.getMessage());
            }

            final int productHierarchySize = (productHierarchyList != null ? productHierarchyList.size() : 0);
            logger.info(productHierarchySize + " Product Hierarchies found ");




            // get a list of IDs. Doing this as the list.contains code will not work using List<ProductHierarchy> in the scenario where one of the parents has changed due to compared objects not being equal
            final List<String> productHierarchyIdList = productHierarchyList.stream().map(ph -> ph.getValue()).collect(Collectors.toList());

            repository.findAll().stream().map(ph -> ph.getValue()).filter(nodeValue -> !productHierarchyIdList.contains(nodeValue)).forEach(id -> productHierarchyUpdateHandler.deleteOldProductHierachy(id));

            productHierarchyList.forEach(productHierarchy -> productHierarchyUpdateHandler.processMessage(productHierarchy));

            latch.countDown();
        } finally {
            MDC.clear();
        }
    }


}
