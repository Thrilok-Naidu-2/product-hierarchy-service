package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeInfo;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public class FlatToTreeTransformer implements PostQueryEntityProcessor<ProductHierarchyNode, ProductHierarchyTreeNode> {

	//can be refactored to own class, with methods to check by level
	private HashSet<ProductHierarchyTreeNode> treeNodes;

	@Override
	public List<ProductHierarchyTreeNode> process(final List<ProductHierarchyNode> entities) {

		treeNodes = new HashSet<ProductHierarchyTreeNode>();
		entities.parallelStream().forEach(e -> processNode(e));

		ArrayList<ProductHierarchyTreeNode> topDownEntities = new ArrayList<ProductHierarchyTreeNode>(treeNodes);
		topDownEntities.sort(Comparator.comparing(ProductHierarchyTreeNode::getLevel));

		return topDownEntities;

	}

	private void processNode(ProductHierarchyNode bottomUpNode) {
		updateTreeNodesSetParents(bottomUpNode.getValue(), bottomUpNode.getLevel(), bottomUpNode.getDescription());


		ArrayList<NodeData> childNodes = new ArrayList<NodeData>(bottomUpNode.getParents());
		childNodes.sort(Comparator.comparing(NodeData::getLevel));
		childNodes.parallelStream().forEach(node -> updateTreeNodesSetParents(node.getValue(), node.getLevel(), node.getDescription()));
		childNodes.add((NodeData) topDownNodeFactory("Child", bottomUpNode.getValue(), bottomUpNode.getLevel(), bottomUpNode.getDescription()));
		childNodes.parallelStream().forEach(node -> updateTreeNodesSetChildren(node.getValue(), node.getLevel(), node.getDescription()));

	}


	private void updateTreeNodesSetParents(String value, String level, String description) {
		HashSet<Integer> levels = getLevelsInTreeSet();
		if (!levels.contains(Integer.valueOf(level))) {
			treeNodes.add((ProductHierarchyTreeNode) topDownNodeFactory("Parent", value, level, description));
		}


	}

	private void updateTreeNodesSetChildren(String value, String level, String description) {
		if (getLevelsInTreeSet().contains(Integer.valueOf(level) - 1)) {
			getNodeByLevel(Integer.valueOf(level) - 1).getChildren().add((NodeData) topDownNodeFactory("Child", value, level, description));
		}

	}

	private HashSet<Integer> getLevelsInTreeSet() {
		return (HashSet<Integer>) treeNodes.parallelStream().map(n -> n.getLevel()).map(n -> Integer.valueOf(n)).collect(Collectors.toSet());
	}

	private ProductHierarchyTreeNode getNodeByLevel(int level) {
		return treeNodes.parallelStream().filter(n -> Integer.valueOf(n.getLevel()) == level).findFirst().get();
	}

	private NodeInfo topDownNodeFactory(String type, String value, String level, String description) {
		if (type.equals("Parent")) {
			return new ProductHierarchyTreeNode(value, level, description, new ArrayList<NodeData>());
		} else if (type.equals("Child")) {
			return new NodeData(value, level, description);
		} else {
			throw new IllegalStateException("Incorrect type of node passed as argument");
		}
	}

}
