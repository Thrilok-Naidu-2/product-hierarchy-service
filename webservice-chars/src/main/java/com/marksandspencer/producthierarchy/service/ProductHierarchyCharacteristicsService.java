package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;

import java.util.List;

public interface ProductHierarchyCharacteristicsService {
    NodeCharacteristics getNodeCharacteristicsByID(final String nodeID);

    MessageResponse updateNodeTaxCodes(final List<NodeTaxCode> nodeTaxCodes);
}
