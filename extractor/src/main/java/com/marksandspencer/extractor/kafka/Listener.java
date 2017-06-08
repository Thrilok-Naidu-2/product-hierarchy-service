package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;


import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

public class Listener {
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
        final I0160Message i0160Message = (I0160Message) FileUtils.convertXmlStringToObject((String) record.value(), I0160Message.class);
        //TODO - get existing list of all productHierarchy keys (child level 8 node ids) then find out ones to be deleted
        final List<ProductHierarchy> productHierarchyList = i0160Parser.parse(i0160Message);

        // delete all the ProductHierarchy documents that are currently in the database but are not in the new extract
        repository.findAll().stream().filter(ph -> !productHierarchyList.contains(ph)).collect(Collectors.toList()).forEach(ph -> productHierarchyUpdateHandler.deleteOldProductHierachy(ph));

        productHierarchyList.forEach(productHierarchy -> productHierarchyUpdateHandler.processMessage(productHierarchy));

        latch.countDown();
    }

    public ProductHierarchyRepository getRepository() {
        return repository;
    }

    public void setRepository(final ProductHierarchyRepository repository) {
        this.repository = repository;
    }

    public ProductHierarchyUpdateHandler getProductHierarchyUpdateHandler() {
        return productHierarchyUpdateHandler;
    }

    public void setProductUpdateHandler(final ProductHierarchyUpdateHandler productUpdateHandler) {
        this.productHierarchyUpdateHandler = productHierarchyUpdateHandler;
    }

}
