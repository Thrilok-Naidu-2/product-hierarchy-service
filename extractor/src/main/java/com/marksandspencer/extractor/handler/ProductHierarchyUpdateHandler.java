package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@EnableMongoAuditing
public class ProductHierarchyUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ProductHierarchyRepository repository;

    @Autowired
    public ProductHierarchyUpdateHandler(ProductHierarchyRepository repository) {
        this.repository = repository;
    }

    public void processNodes(final List<ProductHierarchy> productHierarchyList) {
        logger.info("Number of nodes to save: " + productHierarchyList.size());
        String traceMessage = "Saving product hierarchy nodes.";

        try {
            tracer.start(traceMessage);

            productHierarchyList.forEach(this::save);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private void save(ProductHierarchy productHierarchyNode) {
        String traceMessage = "Saving product hierarchy node: " + productHierarchyNode.getValue();

        try {
            tracer.debugStart(traceMessage);

            repository.save(productHierarchyNode);

            tracer.debugEnd(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

}

