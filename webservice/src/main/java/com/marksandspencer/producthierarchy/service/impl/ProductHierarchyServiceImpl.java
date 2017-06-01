package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.ProductHierarchyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductHierarchyServiceImpl implements ProductHierarchyService {

	private final ProductHierarchyRepository productHierarchyRepository;

	@Autowired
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
	public NodeWithChildren getNodeWithChildrenAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel, final Pageable pageable) {

		final Page<ProductHierarchyNode> childNodesPage = findChildNodesAtLevel(nodeValue, nodeLevel, childrenLevel, pageable);

		final Page<NodeData> childrenDataPage = childNodesPage.map(NodeData::new);

		//Parent node has to be present in at least one of the results otherwise the previous query would have thrown an exception
		final NodeData node = childNodesPage.getContent().get(0).getParents().stream().filter(p -> nodeLevel.equals(p.getLevel())).findFirst().get();

		final NodeWithChildren nodeWithChildren = new NodeWithChildren(node, childrenDataPage);

		return nodeWithChildren;
	}

	private ProductHierarchyNode findNodeWithParentAtLevel(final String nodeValue, final String nodeLevel, final String parentNodeLevel) {
		final ProductHierarchyNode node = productHierarchyRepository.findByValueAndLevelAndParentsLevel(nodeValue, nodeLevel, parentNodeLevel);
		if (node == null) {
			throw new NoNodeFoundException("No level '" + parentNodeLevel + "' parent could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
		}
		return node;
	}

	private Page<ProductHierarchyNode> findChildNodesAtLevel(final String nodeValue, final String nodeLevel, final String childrenLevel, final Pageable pageable) {

		final Page<ProductHierarchyNode> childNodesPage = productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childrenLevel, nodeValue, nodeLevel, pageable);
		if (childNodesPage.getContent().isEmpty()) {
			throw new NoNodeFoundException("No level '" + childrenLevel + "' children could be found for node [value: '" + nodeValue + "', level: '" + nodeLevel + "']");
		}
		return childNodesPage;
	}

}
