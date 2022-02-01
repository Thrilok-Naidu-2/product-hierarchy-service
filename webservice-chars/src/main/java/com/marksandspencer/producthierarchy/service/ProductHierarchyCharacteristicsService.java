package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductHierarchyCharacteristicsService {
    NodeCharacteristics getNodeCharacteristicsByID(final String nodeID);

    Page<NodeCharacteristics> getNodeCharacteristicsListing(final Pageable pageable);
}
