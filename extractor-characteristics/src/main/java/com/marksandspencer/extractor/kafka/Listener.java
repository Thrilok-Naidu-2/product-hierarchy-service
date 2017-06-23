package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Listener {
    @Autowired
    private NodeCharacteristicsRepository repository;

    @Autowired
    private NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler;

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
        final List<NodeCharacteristics> nodeCharacteristicsList = i0160Parser.parse(i0160Message);

        nodeCharacteristicsList.forEach(nodeCharacteristics -> nodeCharacteristicsUpdateHandler.processMessage(nodeCharacteristics));

        latch.countDown();
    }
    
}
