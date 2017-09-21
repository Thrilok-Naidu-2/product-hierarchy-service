package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import com.marksandspencer.producthierarchy.utils.Pager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

	private final ProductHierarchyRepository productHierarchyRepository;

	@Autowired
	public ProductHierarchyServiceImpl(ProductHierarchyRepository productHierarchyRepository) {
		this.productHierarchyRepository = productHierarchyRepository;
	}

	@Override
	public NodeWithParent getNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
		return isBaseNode(nodeLevel) ? getBasedNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel) : getNonBasedNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);
	}

	private NodeWithParent getBasedNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
		ProductHierarchyNode childNode = findBaseNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

		NodeData parentNode = getParent(childNode, parentLevel);

		NodeWithParent nodeWithParent = new NodeWithParent(childNode, parentNode);

		return nodeWithParent;
	}

	private NodeWithParent getNonBasedNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentLevel) {
		ProductHierarchyNode node = findNonBaseNodeWithParentAtLevel(nodeValue, nodeLevel, parentLevel);

		NodeData childNode = getParent(node, nodeLevel);

		NodeData parent = getParent(node, parentLevel);

		NodeWithParent nodeWithParent = new NodeWithParent(childNode, parent);

		return nodeWithParent;
	}

	private NodeData getParent(ProductHierarchyNode node, String parentLevel) {
		return node.getParents().stream().filter(p -> parentLevel.equals(p.getLevel())).findFirst().get();
	}

	@Override
	public NodeWithChildren getNodeWithChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
		return isBaseNode(childrenLevel) ? getNodeWithBaseNodeChildren(nodeValue, nodeLevel, childrenLevel, pageable) : getNodeWithNonBaseNodeChildrenAtLevel(nodeValue, nodeLevel, childrenLevel, pageable);
	}

	private NodeWithChildren getNodeWithBaseNodeChildren(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
		Page<ProductHierarchyNode> childNodesPage = findBaseNodeChildren(nodeValue, nodeLevel, childrenLevel, pageable);

		Page<NodeData> childrenDataPage = childNodesPage.map(NodeData::new);

		NodeData node = findParent(nodeValue, nodeLevel, childrenLevel, childNodesPage);

		NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenDataPage);

		return nodeWithChildren;
	}

	private NodeData findParent(String nodeValue, String nodeLevel, String childrenLevel, Page<ProductHierarchyNode> childNodesPage) {
		if (childNodesPage.getContent().isEmpty()) {
			Pageable firstPage = new PageRequest(0, 1);
			Page<ProductHierarchyNode> firstPageNodes = findBaseNodeChildren(nodeValue, nodeLevel, childrenLevel, firstPage);
			if (firstPageNodes.getContent().size() == 0) {
				throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
			}
			return getParent(firstPageNodes.getContent().get(0), nodeLevel);
		} else {
			return getParent(childNodesPage.getContent().get(0), nodeLevel);
		}
	}

	private NodeWithChildren getNodeWithNonBaseNodeChildrenAtLevel(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
		List<ProductHierarchyNode> childNodes = findNonBaseNodeChildren(nodeValue, nodeLevel, childrenLevel);

		List<NodeData> childrenData = childNodes.stream().map(phn -> getParent(phn, childrenLevel)).distinct().collect(toList());

		Page<NodeData> childrenDataPage = Pager.createPage(childrenData, pageable);

		NodeData node = getParent(childNodes.get(0), nodeLevel);

		NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenDataPage);

		return nodeWithChildren;
	}

	private boolean isBaseNode(String nodeLevel) {
		return HierarchyLevel.ITEM == HierarchyLevel.fromCode(nodeLevel);
	}

	private ProductHierarchyNode findBaseNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
		ProductHierarchyNode node = productHierarchyRepository.findByValueAndLevelAndParentsLevel(nodeValue, nodeLevel, parentNodeLevel);
		if (node == null) {
			throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
		}
		return node;
	}

	private ProductHierarchyNode findNonBaseNodeWithParentAtLevel(String nodeValue, String nodeLevel, String parentNodeLevel) {
		List<ProductHierarchyNode> nodesWithParent = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, parentNodeLevel);
		if (nodesWithParent.isEmpty()) {
			throw noNodeFoundWithParentException(nodeValue, nodeLevel, parentNodeLevel);
		}
		return nodesWithParent.get(0);
	}

	private NoNodeFoundException noNodeFoundWithParentException(String nodeValue, String nodeLevel, String parentNodeLevel) {
		return new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
	}

	private Page<ProductHierarchyNode> findBaseNodeChildren(String nodeValue, String nodeLevel, String childrenLevel, Pageable pageable) {
		Page<ProductHierarchyNode> childNodesPage = productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childrenLevel, nodeValue, nodeLevel, pageable);
		if (childNodesPage.getTotalElements() == 0) {
			throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
		}
		return childNodesPage;
	}

	private List<ProductHierarchyNode> findNonBaseNodeChildren(String nodeValue, String nodeLevel, String childrenLevel) {
		List<ProductHierarchyNode> childNodes = productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(nodeValue, nodeLevel, childrenLevel);
		if (childNodes.isEmpty()) {
			throw noNodeFoundWithChildrenException(nodeValue, nodeLevel, childrenLevel);
		}
		return childNodes;
	}

	private NoNodeFoundException noNodeFoundWithChildrenException(String nodeValue, String nodeLevel, String childrenLevel) {
		return new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
	}

}
