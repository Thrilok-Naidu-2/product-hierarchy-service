package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Component
public class ProductHierarchyDeletionHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    private final ProductHierarchyRepository repository;

    @Autowired
    public ProductHierarchyDeletionHandler(ProductHierarchyRepository repository) {
        this.repository = repository;
    }

    public void processNodes(final List<ProductHierarchy> productHierarchyList) {
        String traceMessage = "Finding and deleting obsolete nodes.";

        try {
            tracer.start(traceMessage);

            // get a list of IDs. Doing this as the list.contains code will not work using List<ProductHierarchy> in the scenario where one of the parents has changed due to compared objects not being equal
            final List<String> nodeIds = getNodeIdsFromProductHierarchyList(productHierarchyList);
            deleteFromRepositoryWhereIdNotInList(nodeIds);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private List<String> getNodeIdsFromProductHierarchyList(List<ProductHierarchy> productHierarchyList) {
        return productHierarchyList.stream().map(ProductHierarchy::getValue).collect(toList());
    }

    private void deleteFromRepositoryWhereIdNotInList(final List<String> nodeIds) {

        List<ProductHierarchy> existingNodes = repository.findAll();
        logger.info("Number of existing nodes: {}", existingNodes.size());

        Stream<String> existingNodeIds = existingNodes.stream().map(ProductHierarchy::getValue);

        List<String> existingNodeIdsNotInList = existingNodeIds.filter(nodeValue -> !nodeIds.contains(nodeValue)).collect(toList());

        deleteNodesFromRepository(existingNodeIdsNotInList);
    }

    private void deleteNodesFromRepository(final List<String> nodeIds) {
        logger.debug("Number of nodes to delete: {}", nodeIds.size());
        String traceMessage = "Deleting product hierarchy nodes.";

        try {
            tracer.start(traceMessage);

            nodeIds.forEach(this::delete);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private void delete(String nodeId) {
        String traceMessage = "Deleting product hierarchy node: " + nodeId;

        try {
            tracer.debugStart(traceMessage);

            repository.deleteById(nodeId);

            tracer.debugEnd(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }
}

