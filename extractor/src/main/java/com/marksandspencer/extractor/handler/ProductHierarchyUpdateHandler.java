package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;

import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class ProductHierarchyUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    public void processMessage(final ProductHierarchy productHierarchy) {
        MDC.put("productHierarchyId", productHierarchy.getValue());
        productHierarchyRepository.save(productHierarchy);
        logger.info("Location saved successfully");
    }

    public void setProductHierarchyRepository(final ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    public void deleteOldProductHierachy(final String productHierarchyId) {
        MDC.put("productHierarchyId", productHierarchyId);
        logger.info("Location already exists");
        productHierarchyRepository.delete(productHierarchyId);
    }
}

