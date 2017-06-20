package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class ProductHierarchyUpdateHandler {

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    public void processMessage(final ProductHierarchy productHierarchy) {
        productHierarchyRepository.save(productHierarchy);
    }

    public void setProductHierarchyRepository(final ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    public void deleteOldProductHierachy(final String productHierarchyId) {
        productHierarchyRepository.delete(productHierarchyId);
    }
}

