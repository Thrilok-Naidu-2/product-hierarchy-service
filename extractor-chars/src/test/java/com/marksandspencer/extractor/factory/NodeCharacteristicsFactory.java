package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;

public class NodeCharacteristicsFactory {

    public static NodeCharacteristics buildNodeCharacteristics(final String id) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setId(id);

        return nodeCharacteristics;
    }
}
