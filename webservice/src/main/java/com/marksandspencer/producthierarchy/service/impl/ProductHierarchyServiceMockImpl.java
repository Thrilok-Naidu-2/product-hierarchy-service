package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.springframework.stereotype.Service;

@Service
public class ProductHierarchyServiceMockImpl implements ProductHierarchyService {

    @Override
    public NodeWithParent getNodeWithParentAtLevel(final String nodeValue, final String nodeLevel, final String parentLevel) {
        return null;
    }

    @Override
    public NodeWithChildren getNodeWithChildrenAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel) {
        return null;
    }

}
