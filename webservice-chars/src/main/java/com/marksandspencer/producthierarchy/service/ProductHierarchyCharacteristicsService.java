package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;

public interface ProductHierarchyCharacteristicsService {
    public NodeCharacteristics getNodeCharacteristicsByID(final String nodeID);
}
