package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.domain.response.MessageResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.request.NodeTaxCode;
import com.marksandspencer.producthierarchy.handler.NodeTaxCodeUpdateEventHandler;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductHierarchyCharacteristicsServiceImpl implements ProductHierarchyCharacteristicsService {
    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    private final NodeTaxCodeUpdateEventHandler nodeTaxCodeUpdateEventHandler;

    @Autowired
    public ProductHierarchyCharacteristicsServiceImpl(final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository, final NodeTaxCodeUpdateEventHandler nodeTaxCodeUpdateEventHandler) {
        this.productHierarchyCharacteristicsRepository = productHierarchyCharacteristicsRepository;
        this.nodeTaxCodeUpdateEventHandler = nodeTaxCodeUpdateEventHandler;
    }

    @Override
    public NodeCharacteristics getNodeCharacteristicsByID(final String nodeID) {
        return productHierarchyCharacteristicsRepository.findByNodeID(nodeID);
    }

    @Override
    public MessageResponse updateNodeTaxCodes(final List<NodeTaxCode> nodeTaxCodes) {
        nodeTaxCodeUpdateEventHandler.sendEventMessage(nodeTaxCodes);
        final List<String> nodeIds = nodeTaxCodes.stream().map(nodeTaxCode -> nodeTaxCode.getNodeId()).collect(Collectors.toList());
        return new MessageResponse("The Node Ids: " + Arrays.toString(nodeIds.toArray()) + " with Tax codes have been successfully sent for update");
    }

    @Override
    public Page<NodeCharacteristics> getNodeCharacteristicsListing(final Pageable pageable) {

        Page<NodeCharacteristics> nodeCharacteristicsListing = productHierarchyCharacteristicsRepository.findAll(pageable);

        return nodeCharacteristicsListing;
    }


}
