package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;

import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class ProductHierarchyUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    public void processMessage(final List<ProductHierarchy> productHierarchyList) {
        int index = 1;
        final int productHierarchySize = (productHierarchyList != null ? productHierarchyList.size() : 0);
        for (ProductHierarchy productHierarchy : productHierarchyList) {
            MDC.put("Value", productHierarchy.getValue());
            logger.info("Storing ProductHierarchy " + index + " of " + productHierarchySize);
            productHierarchyRepository.save(productHierarchy);
            logger.info("Successfully stored ProductHierarchy " + index + " of " + productHierarchySize);
            index++;
        }
    }

    public void setProductHierarchyRepository(final ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    public void deleteOldProductHierachy(final String productHierarchyId) {
        MDC.put("productHierarchyId", productHierarchyId);
        logger.info("ProductHierarchy already exists");
        productHierarchyRepository.delete(productHierarchyId);
    }
}

