package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.domain.persistence.delete.HierCharsDelete;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

import static java.util.stream.Collectors.toList;

@Component
public class NodeCharacteristicsDeletionHandler extends NodeCharacteristicsHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);



    public void processMessages(final List<NodeCharacteristics> nodeCharacteristicsList) {
        String traceMessage = "Finding and deleting obsolete nodes.";
        String sourceTransactionId = nodeCharacteristicsList.get(0).getSourceTransactionId();
        Instant lastUpdated = nodeCharacteristicsList.get(0).getLastUpdated();
        Instant lastUpdatedSource = nodeCharacteristicsList.get(0).getLastUpdatedSource();
        try {
            tracer.start(traceMessage);

            final List<String> nodeIds = getNodeIdsFromCharacteristicsList(nodeCharacteristicsList);
            deleteFromRepositoryWhereIdNotInList(nodeIds, sourceTransactionId, lastUpdated, lastUpdatedSource);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private void deleteFromRepositoryWhereIdNotInList(final List<String> nodeIds, String sourceTransactionId, Instant lastUpdated, Instant lastUpdatedSource) {

        final List<String> deletionNodeIds = getRepositoryNodeIdsNotInList(nodeIds);
        logger.info("DeletionNodeIds: {}", deletionNodeIds.size());
        /**
         * In order to consider delete event recon
         * here we have created a delete collection to save the deleted nodeIds of HierarchyChars.
         * In this method NodeIds are been deleted from the repo
         * Before deleting we are saving it.After the Event Reconcilation newly added Collection(containing deleted nodeIds) will gets deleted.
         * L50 -L56
         */
        HierCharsDelete deleteInfo = new HierCharsDelete();
        deleteInfo.setNodeID(deletionNodeIds);
        deleteInfo.setSourceTransactionId(sourceTransactionId);
        deleteInfo.setLastUpdated(lastUpdated);
        deleteInfo.setLastUpdatedSource(lastUpdatedSource);
        nodeCharacteristicsDeleteRepository.save(deleteInfo);
        deleteNodesFromRepository(deletionNodeIds);
    }

    private List<String> getRepositoryNodeIdsNotInList(final List<String> filterNodeIds) {
        final List<String> repositoryNodeIds = getRepositoryNodeIds();
        return getListElementsNotPresentInList(repositoryNodeIds, filterNodeIds);
    }

    private void deleteNodesFromRepository(final List<String> nodeIds) {
        logger.debug("Number of nodes to delete: {}", nodeIds.size());
        String traceMessage = "Deleting characteristics nodes.";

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
        String traceMessage = "Deleting characteristics node: " + nodeId;

        try {
            tracer.debugStart(traceMessage);

            repository.deleteById(nodeId);

            tracer.debugEnd(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

    private List<String> getRepositoryNodeIds() {
        final List<NodeCharacteristics> nodeCharacteristicsList = repository.findAll();
        logger.info("Number of existing nodes: {}", nodeCharacteristicsList.size());

        return getNodeIdsFromCharacteristicsList(nodeCharacteristicsList);
    }

    private List<String> getNodeIdsFromCharacteristicsList(final List<NodeCharacteristics> nodeCharacteristicsList) {
        return nodeCharacteristicsList.stream().map(nodeCharacteristics -> nodeCharacteristics.getNodeID()).collect(toList());
    }

    private <T> List<T> getListElementsNotPresentInList(final List<T> list, final List<T> filterList) {
        return list.stream().filter(element -> !filterList.contains(element)).collect(toList());
    }

}
