package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class NodeCharacteristicsUpdateHandler {

    @Autowired
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    public void processMessage(final NodeCharacteristics nodeCharacteristics) {
        nodeCharacteristicsRepository.save(nodeCharacteristics);
    }

    public void deleteById(final String id) {
        nodeCharacteristicsRepository.delete(id);
    }

    public void setNodeCharacteristicsRepository(final NodeCharacteristicsRepository nodeCharacteristicsRepository) {
        this.nodeCharacteristicsRepository = nodeCharacteristicsRepository;
    }

}

