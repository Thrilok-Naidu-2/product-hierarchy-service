package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public abstract class NodeCharacteristicsHandler {
    @Autowired
    protected NodeCharacteristicsRepository repository;

    public abstract void processMessages(final List<NodeCharacteristics> nodeCharacteristicsList);

    public void setRepository(final NodeCharacteristicsRepository repository) {
        this.repository = repository;
    }
}
