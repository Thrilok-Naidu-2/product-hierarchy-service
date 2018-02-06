package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.service.NodeQueryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public abstract class AbstractNodeQueryService implements NodeQueryService {

    Logger logger = LoggerFactory.getLogger(AbstractNodeQueryService.class);

    protected NodeData getParent(ProductHierarchyNode node, String parentLevel) {
        return node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();
    }

    protected NoNodeFoundException noNodeFoundWithParentException(String nodeValue, String nodeLevel, String parentNodeLevel) {
        return new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected NoNodeFoundException noNodeFoundWithChildrenException(String nodeValue, String nodeLevel, String childrenLevel) {
        return new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected void validateRequestAndResponseNodeValues(List<String> nodeValues, List<NodeWithParent> nodesWithParents, String nodeLevel, String parentNodeLevel) {
        List<String> uniqueRequestNodeValues = new ArrayList<>(new HashSet<>(nodeValues));
        List<String> responseNodeValues = nodesWithParents.stream().map(x -> x.getValue()).collect(Collectors.toList());

        if (uniqueRequestNodeValues.size() != responseNodeValues.size()) {
            uniqueRequestNodeValues.removeAll(responseNodeValues);
            logger.warn("No level '" + parentNodeLevel + "' parent could be found for the given node values:" + Arrays.toString(uniqueRequestNodeValues.toArray()) + " and node level: '" + nodeLevel + "'");
        }

    }

}
