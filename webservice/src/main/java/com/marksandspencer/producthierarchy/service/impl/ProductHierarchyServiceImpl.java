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

		final ProductHierarchyNode node = findNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

		//Parent has to be present otherwise the previous query would have thrown an exception
		final NodeData parent = node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();

		final NodeWithParent nodeWithParent = new NodeWithParent(node, parent);

		return nodeWithParent;
	}

	@Override
	public NodeWithChildren getNodeWithChildrenAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel) {

		final List<ProductHierarchyNode> childNodes = findChildNodesAtLevel(nodeValue, nodeLevel, childrenLevel);

		//Parent node has to be present in at least one of the results otherwise the previous query would have thrown an exception
		final NodeData node = childNodes.get(0).getParents().stream().filter(p -> nodeLevel.equals(p.getLevel())).findFirst().get();

		final List<NodeData> childrenData = childNodes.stream().map(NodeData::new).collect(Collectors.toList());

		final NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenData);

		return nodeWithChildren;
	}

	private ProductHierarchyNode findNodeWithParentAtLevel(final String nodeValue, final String nodeLevel, final String parentNodeLevel) {
		final ProductHierarchyNode node = productHierarchyRepository.findByValueAndLevelAndParentsLevel(nodeValue, nodeLevel, parentNodeLevel);
		if (node == null) {
			throw new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
		}
		return node;
	}

	private List<ProductHierarchyNode> findChildNodesAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel) {
		final List<ProductHierarchyNode> childNodes = productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childrenLevel, nodeValue, nodeLevel);
		if (childNodes.isEmpty()) {
			throw new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
		}
		return childNodes;
	}

}
