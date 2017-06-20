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

        final List<ProductHierarchy> productHierarchyList = i0160Parser.parse(i0160Message);

        // get a list of IDs. Doing this as the list.contains code will not work using List<ProductHierarchy> in the scenario where one of the parents has changed due to compared objects not being equal
        final List<String> productHierarchyIdList = productHierarchyList.stream().map(ph -> ph.getValue()).collect(Collectors.toList());

        repository.findAll().stream().map(ph -> ph.getValue()).filter(nodeValue -> !productHierarchyIdList.contains(nodeValue)).forEach(id -> productHierarchyUpdateHandler.deleteOldProductHierachy(id));

        productHierarchyList.forEach(productHierarchy -> productHierarchyUpdateHandler.processMessage(productHierarchy));

        latch.countDown();
    }


}
