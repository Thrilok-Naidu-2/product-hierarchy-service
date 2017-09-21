package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.service.NodeQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NodeQueryServiceSelector {

    private final BaseNodeQueryService baseNodeQueryService;

    private final NonBaseNodeQueryService nonBaseNodeQueryService;

    @Autowired
    public NodeQueryServiceSelector(BaseNodeQueryService baseNodeQueryService, NonBaseNodeQueryService nonBaseNodeQueryService) {
        this.baseNodeQueryService = baseNodeQueryService;
        this.nonBaseNodeQueryService = nonBaseNodeQueryService;
    }

    public NodeQueryService getNodeQueryService(String nodeLevel) {
        if (isBaseNode(nodeLevel)) {
            return baseNodeQueryService;
        } else {
            return nonBaseNodeQueryService;
        }
    }

    private boolean isBaseNode(String nodeLevel) {
        return HierarchyLevel.ITEM == HierarchyLevel.fromCode(nodeLevel);
    }

}
