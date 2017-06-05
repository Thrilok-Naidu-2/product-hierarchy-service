package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import org.springframework.data.domain.Pageable;

public interface ProductHierarchyService {

    NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel);

    NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable);
}
