package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.service.NodeQueryService;

public abstract class AbstractNodeQueryService implements NodeQueryService {

    protected NodeData getParent(ProductHierarchyNode node, String parentLevel) {
        return node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();
    }

    protected NoNodeFoundException noNodeFoundWithParentException(String nodeValue, String nodeLevel, String parentNodeLevel) {
        return new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected NoNodeFoundException noNodeFoundWithChildrenException(String nodeValue, String nodeLevel, String childrenLevel) {
        return new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
    }

    protected NoNodeFoundException noNodesFoundWithParentException(String nodeLevel, String parentNodeLevel) {
        return new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for the given node values and node level: '" + nodeLevel + "'");
    }

}
