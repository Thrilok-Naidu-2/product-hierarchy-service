package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NodeCharacteristicsUpdateHandler extends NodeCharacteristicsHandler {

    public void processMessages(final List<NodeCharacteristics> nodeCharacteristicsList) {
        nodeCharacteristicsList.forEach(nodeCharacteristics -> repository.save(nodeCharacteristics));
    }

}

