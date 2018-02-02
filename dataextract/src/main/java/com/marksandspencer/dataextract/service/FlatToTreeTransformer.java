package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FlatToTreeTransformer implements PostQueryEntityProcessor<ProductHierarchyNode, ProductHierarchyTreeNode> {

	@Override
	public List<ProductHierarchyTreeNode> process(final List<ProductHierarchyNode> entities) {
		return entities.parallelStream().map(e -> invertNode(e)).collect(Collectors.toList());

	}

	private ProductHierarchyTreeNode invertNode(ProductHierarchyNode bottomUpNode) {
		ArrayList<NodeData> childNodes = new ArrayList<NodeData>(bottomUpNode.getParents());
		childNodes.sort(Comparator.comparing(NodeData::getLevel));
		NodeData levelOneNode = childNodes.get(0);
		ProductHierarchyTreeNode invertedNode = new ProductHierarchyTreeNode(levelOneNode.getValue(), levelOneNode.getLevel(), levelOneNode.getDescription(), null);
		childNodes.remove(0);
		childNodes.add(new NodeData(bottomUpNode.getValue(), bottomUpNode.getLevel(), bottomUpNode.getDescription()));
		invertedNode.setChildren(childNodes);

		return invertedNode;
	}

}
