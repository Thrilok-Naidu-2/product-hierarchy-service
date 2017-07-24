package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class NodeCharacteristicsDeletionHandler extends NodeCharacteristicsHandler {

    public void processMessages(final List<NodeCharacteristics> nodeCharacteristicsList) {
        final List<String> nodeIds = getNodeIdsFromCharacteristicsList(nodeCharacteristicsList);
        deleteFromRepositoryWhereIdNotInList(nodeIds);
    }

    private void deleteFromRepositoryWhereIdNotInList(final List<String> nodeIds) {
        final List<String> deletionNodeIds = getRepositoryNodeIdsNotInList(nodeIds);
        deleteNodesFromRepository(deletionNodeIds);
    }

    private List<String> getRepositoryNodeIdsNotInList(final List<String> filterNodeIds) {
        final List<String> repositoryNodeIds = getRepositoryNodeIds();
        return getListElementsNotPresentInList(repositoryNodeIds, filterNodeIds);
    }

    private void deleteNodesFromRepository(final List<String> nodeIds) {
        nodeIds.stream().forEach(nodeId -> repository.delete(nodeId));
    }

    private List<String> getRepositoryNodeIds() {
        final List<NodeCharacteristics> nodeCharacteristicsList = repository.findAll();
        return getNodeIdsFromCharacteristicsList(nodeCharacteristicsList);
    }

    private List<String> getNodeIdsFromCharacteristicsList(final List<NodeCharacteristics> nodeCharacteristicsList) {
        return nodeCharacteristicsList.stream().map(nodeCharacteristics -> nodeCharacteristics.getId()).collect(Collectors.toList());
    }

    private static <T> List<T> getListElementsNotPresentInList(final List<T> list, final List<T> filterList) {
        return list.stream().filter(element -> !filterList.contains(element)).collect(Collectors.toList());
    }

}
