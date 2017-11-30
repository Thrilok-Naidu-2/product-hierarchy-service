package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;

public interface ProductHierarchyCharacteristicsService {
    NodeCharacteristics getNodeCharacteristicsByID(final String nodeID);
}
