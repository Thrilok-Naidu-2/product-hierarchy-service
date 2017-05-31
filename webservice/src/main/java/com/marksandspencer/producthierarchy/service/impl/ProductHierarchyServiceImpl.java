package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

	private final ProductHierarchyRepository productHierarchyRepository;

	public ProductHierarchyServiceImpl(final ProductHierarchyRepository productHierarchyRepository) {
		this.productHierarchyRepository = productHierarchyRepository;
	}

	@Override
	public NodeWithParent getNodeWithParentAtLevel(final String nodeValue, final String nodeLevel, final String parentLevel) {
		//TODO: nodeLevel seems redundant. Remove it if it is true.

		final ProductHierarchyNode node = findNodeWithParentAtLevel(nodeValue, parentLevel);

		//Parent has to be present at this point otherwise the previous query would have thrown an exception
		final NodeData parent = node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();

		final NodeWithParent nodeWithParent = new NodeWithParent(node, parent);

		return nodeWithParent;
	}

	@Override
	public NodeWithChildren getNodeWithChildrenAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel) {
		//TODO: nodeLevel seems redundant. Remove it if it is true.

		final ProductHierarchyNode node = findNode(nodeValue);

		final List<ProductHierarchyNode> childNodes = productHierarchyRepository.findByLevelAndParentsValue(childrenLevel, nodeValue);

		final List<NodeData> childrenData = childNodes.stream().map(NodeData::new).collect(Collectors.toList());

		final NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenData);

		return nodeWithChildren;
	}

	private ProductHierarchyNode findNode(final String nodeValue) {
		final ProductHierarchyNode node = productHierarchyRepository.findOne(nodeValue);
		if (node == null) {
			throw new NoNodeFoundException("Node '" + nodeValue + "' could not be found");
		}

		return node;
	}

	private ProductHierarchyNode findNodeWithParentAtLevel(final String nodeValue, final String parentNodeLevel) {
		final ProductHierarchyNode node = productHierarchyRepository.findByValueAndParentsLevel(nodeValue, parentNodeLevel);
		if (node == null) {
			throw new NoNodeFoundException("Node '" + nodeValue + "' could not be found with any parent at level '" + parentNodeLevel + "'");
		}
		return node;
	}

}
