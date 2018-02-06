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

	private ArrayList<ProductHierarchyTreeNode> topDownEntities;

	@Override
	public List<ProductHierarchyTreeNode> process(final List<ProductHierarchyNode> entities) {
		topDownEntities = new ArrayList<ProductHierarchyTreeNode>();
		entities.stream().forEach(e -> updateTopDownEntities(processNode(e)));
		topDownEntities.sort(Comparator.comparing(ProductHierarchyTreeNode::getLevel));

		return topDownEntities;

	}

	private void updateTopDownEntities(ArrayList<ProductHierarchyTreeNode> processedNodes) {
		processedNodes.forEach(node -> {
			ArrayList<ProductHierarchyTreeNode> duplicateNodes = (ArrayList<ProductHierarchyTreeNode>) topDownEntities.stream().filter(e -> e.getLevel().equals(node.getLevel())).filter(e -> e.getValue().equals(node.getValue())).filter(e -> e.getDescription().equals(node.getDescription()))
					.filter(e -> !(e.getChildren().equals(node.getChildren()))).collect(Collectors.toList());
			if (!duplicateNodes.isEmpty()) {
				ProductHierarchyTreeNode combinedNode = (ProductHierarchyTreeNode) topDownNodeFactory("Parent", duplicateNodes.get(0).getValue(), duplicateNodes.get(0).getLevel(), duplicateNodes.get(0).getDescription());
				duplicateNodes.forEach(d -> combinedNode.getChildren().addAll(d.getChildren()));
				combinedNode.getChildren().addAll(node.getChildren());
				topDownEntities.removeAll(duplicateNodes);
				topDownEntities.add(combinedNode);
			} else {
				topDownEntities.add(node);
			}
		});

	}

	private ArrayList<ProductHierarchyTreeNode> processNode(ProductHierarchyNode bottomUpNode) {
		treeNodes = new HashSet<ProductHierarchyTreeNode>();
		updateTreeNodesSetParents(bottomUpNode.getValue(), bottomUpNode.getLevel(), bottomUpNode.getDescription());

		ArrayList<NodeData> childNodes = new ArrayList<NodeData>(bottomUpNode.getParents());
		childNodes.sort(Comparator.comparing(NodeData::getLevel));
		childNodes.stream().forEach(node -> updateTreeNodesSetParents(node.getValue(), node.getLevel(), node.getDescription()));
		childNodes.add((NodeData) topDownNodeFactory("Child", bottomUpNode.getValue(), bottomUpNode.getLevel(), bottomUpNode.getDescription()));
		childNodes.stream().forEach(node -> updateTreeNodesSetChildren(node.getValue(), node.getLevel(), node.getDescription()));

		ArrayList<ProductHierarchyTreeNode> topDownEntities = new ArrayList<ProductHierarchyTreeNode>(treeNodes);
		topDownEntities.removeIf(node -> this.topDownEntities.contains(node));
		topDownEntities.sort(Comparator.comparing(ProductHierarchyTreeNode::getLevel));
		//treeNodes.clear();

		return topDownEntities;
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
		return (HashSet<Integer>) treeNodes.stream().map(n -> n.getLevel()).map(n -> Integer.valueOf(n)).collect(Collectors.toSet());
	}

	private ProductHierarchyTreeNode getNodeByLevel(int level) {
		return treeNodes.stream().filter(n -> Integer.valueOf(n.getLevel()) == level).findFirst().get();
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
