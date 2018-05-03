package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeIdTaxCode;
import com.marksandspencer.producthierarchy.handler.NodeIdTaxCodeUpdateEventHandler;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductHierarchyCharacteristicsServiceImpl implements ProductHierarchyCharacteristicsService {
    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    private final NodeIdTaxCodeUpdateEventHandler nodeIdTaxCodeUpdateEventHandler;

    @Autowired
    public ProductHierarchyCharacteristicsServiceImpl(final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository, final NodeIdTaxCodeUpdateEventHandler nodeIdTaxCodeUpdateEventHandler) {
        this.productHierarchyCharacteristicsRepository = productHierarchyCharacteristicsRepository;
        this.nodeIdTaxCodeUpdateEventHandler = nodeIdTaxCodeUpdateEventHandler;
    }

    @Override
    public NodeCharacteristics getNodeCharacteristicsByID(final String nodeID) {
        return productHierarchyCharacteristicsRepository.findByNodeID(nodeID);
    }

    @Override
    public MessageResponse updateNodeIdTaxCodes(final List<NodeIdTaxCode> nodeIdTaxCodes) {
        nodeIdTaxCodeUpdateEventHandler.sentEventMessage(nodeIdTaxCodes);
        return new MessageResponse("The Nodes Ids with Tax codes have been successfully sent to process the Update");
    }


}
