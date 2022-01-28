package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyCharacteristicsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class ProductHierarchyCharacteristicsServiceImpl implements ProductHierarchyCharacteristicsService {
    private final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;


    @Autowired
    public ProductHierarchyCharacteristicsServiceImpl(final ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository) {
        this.productHierarchyCharacteristicsRepository = productHierarchyCharacteristicsRepository;

    }

    @Override
    public NodeCharacteristics getNodeCharacteristicsByID(final String nodeID) {
        return productHierarchyCharacteristicsRepository.findByNodeID(nodeID);
    }

    @Override
    public Page<NodeCharacteristics> getNodeCharacteristicsListing(final Pageable pageable) {
        return  productHierarchyCharacteristicsRepository.findAll(pageable);
    }

}
