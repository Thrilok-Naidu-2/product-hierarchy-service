package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductHierarchyService {

    NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel);

    List<NodeWithParent> getNodesWithParentAtLevel(List<String> nodeValues, String nodeLevel, String parentNodeLevel);

    NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable);
}
