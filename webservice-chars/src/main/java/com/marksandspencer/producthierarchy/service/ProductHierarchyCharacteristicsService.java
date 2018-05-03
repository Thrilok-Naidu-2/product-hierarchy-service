package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;

import java.util.List;

public interface ProductHierarchyCharacteristicsService {
    NodeCharacteristics getNodeCharacteristicsByID(final String nodeID);

    MessageResponse updateNodeIdTaxCodes(final List<NodeIdTaxCode> nodeIdTaxCodes);
}
