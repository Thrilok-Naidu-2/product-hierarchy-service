package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import org.springframework.stereotype.Service;

@Service
public class ProductHierarchyCharacteristicsServiceImpl implements ProductHierarchyCharacteristicsService {
    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    public ProductHierarchyCharacteristicsServiceImpl(final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository) {
        this.productHierarchyCharacteristicsRepository = productHierarchyCharacteristicsRepository;
    }

    @Override
    public NodeCharacteristics getNodeCharacteristicsByID(final String nodeID) {
        return productHierarchyCharacteristicsRepository.findByNodeID(nodeID);
    }
}
