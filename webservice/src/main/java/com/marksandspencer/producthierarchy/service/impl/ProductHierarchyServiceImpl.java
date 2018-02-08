package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

	private final NodeQueryServiceSelector nodeQueryServiceSelector;

	@Autowired
	public ProductHierarchyServiceImpl(NodeQueryServiceSelector nodeQueryServiceSelector) {
		this.nodeQueryServiceSelector = nodeQueryServiceSelector;
	}

	@Override
	public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
		return nodeQueryServiceSelector.getNodeQueryService(nodeLevel).getNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);
	}

	@Override
	public List<NodeWithParent> getNodesWithParentAtLevel(List<String> nodeIds, String nodeLevel, String parentLevel) {
		return nodeQueryServiceSelector.getNodeQueryService(nodeLevel).getNodesWithParentAtLevel(nodeIds, nodeLevel, parentLevel);
	}

	@Override
	public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
		return nodeQueryServiceSelector.getNodeQueryService(childrenLevel).getNodeWithChildrenAtLevel(nodeValue, nodeLevel, childrenLevel, pageable);
	}

}
