package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.domain.ProductHierarchyTreeNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

@Component
public class FlatToTreeTransformer implements PostQueryEntityProcessor<ProductHierarchyNode, ProductHierarchyTreeNode> {

	@Override
	public List<ProductHierarchyTreeNode> process(final List<ProductHierarchyNode> flatNodes) {

		ConcurrentMap<String, ProductHierarchyTreeNode> treeNodes = new ConcurrentHashMap<>();

		flatNodes.parallelStream().flatMap(this::getTreeNodesFromFlatNode).forEach(treeNode -> merge(treeNodes, treeNode));

		ArrayList<ProductHierarchyTreeNode> orderedTreeNodes = getOrderedTreeNodes(treeNodes.values());

		return orderedTreeNodes;
	}

	private Stream<ProductHierarchyTreeNode> getTreeNodesFromFlatNode(ProductHierarchyNode flatNode) {

		List<NodeData> allNodesDataInOrder = breakUpFlatNodeToLevelOrderedNodeData(flatNode);

		List<ProductHierarchyTreeNode> treeNodes = new ArrayList<>();

		for (int i = 0; i < allNodesDataInOrder.size(); i++) {
			NodeData parent = allNodesDataInOrder.get(i);

			List<NodeData> children = new ArrayList<>();
			if (i > 0) {
				children.add(allNodesDataInOrder.get(i - 1));
			}

			ProductHierarchyTreeNode treeNode = new ProductHierarchyTreeNode(parent, children);
			treeNodes.add(treeNode);
		}

		return treeNodes.parallelStream();
	}

	private List<NodeData> breakUpFlatNodeToLevelOrderedNodeData(ProductHierarchyNode flatNode) {
		List<NodeData> parents = flatNode.getParents();

		NodeData childNode = new NodeData(flatNode);

		List<NodeData> allNodesInOrder = new ArrayList<>(parents.size() + 1);
		allNodesInOrder.add(childNode);
		allNodesInOrder.addAll(parents);

		return allNodesInOrder;
	}

	private void merge(ConcurrentMap<String, ProductHierarchyTreeNode> treeNodes, ProductHierarchyTreeNode newNode) {

		ProductHierarchyTreeNode existingNode = treeNodes.putIfAbsent(getNodeKey(newNode), newNode);

		if (existingNode != null) {
			newNode.getChildren().forEach(c -> addChildSync(existingNode, c));
		}
	}

	private void addChildSync(ProductHierarchyTreeNode targetNode, NodeData child) {
		synchronized (targetNode) {
			List<NodeData> children = targetNode.getChildren();
			if (!children.contains(child)) {
				children.add(child);
			}
		}
	}

	private String getNodeKey(ProductHierarchyTreeNode node) {
		return "id:" + node.getValue() + ",level:" + node.getLevel();
	}

	private ArrayList<ProductHierarchyTreeNode> getOrderedTreeNodes(Collection<ProductHierarchyTreeNode> treeNodes) {

		//Sorting was not a requirement at the time of development but implemented for better user experience.

		ArrayList<ProductHierarchyTreeNode> orderedTreeNodes = new ArrayList<>(treeNodes);

		orderedTreeNodes.sort(Comparator.comparing(ProductHierarchyTreeNode::getLevel).thenComparing(ProductHierarchyTreeNode::getValue));

		orderedTreeNodes.forEach(node -> node.getChildren().sort(Comparator.comparing(NodeData::getValue)));

		return orderedTreeNodes;
	}
}
