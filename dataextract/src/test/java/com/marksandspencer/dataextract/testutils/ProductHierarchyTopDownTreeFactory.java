package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.HierarchyLevel;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildren;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.springframework.util.Assert.isTrue;

public class ProductHierarchyTopDownTreeFactory {

	public static final String NODE_ID_BASE = "nodeId";

	public static final String NODE_DESC_BASE = "nodeDesc";

	public static final HierarchyLevel[] LEVELS = HierarchyLevel.values();

	public static final int DEFAULT_TOP_LEVEL = 1;

	public static final int DEFAULT_DEPTH = LEVELS.length -  1;

	public static List<NodeWithChildren> buildFullTree(int breadth) {

		return buildTree(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
	}

	public static List<NodeWithChildren> buildTree(int topLevel, int depth, int breadth) {
		isTrue(topLevel >= 1 && topLevel <= LEVELS.length - 1);
		isTrue((topLevel + depth) <= LEVELS.length);

		List<NodeWithChildren> nodes = new ArrayList<>();

		buildNodes(1, topLevel, depth, breadth, NODE_ID_BASE, NODE_DESC_BASE, nodes);

		sort(nodes);

		return nodes;
	}

	private static void buildNodes(int childIndex, int currentLevel, int depth, int breadth, String parentId, String parentDesc, List<NodeWithChildren> nodes) {

		List<NodeData> children = new ArrayList<>();

		NodeWithChildren node = new NodeWithChildren(
				createNodeData(childIndex, currentLevel, parentId, parentDesc),
				children
		);

		if (!isLeaf(currentLevel, depth)) {
			for (int i = 1; i <= breadth; i++) {
				children.add(createNodeData(i, currentLevel + 1, node.getValue(), node.getDescription()));
				buildNodes(i, currentLevel + 1, depth, breadth, node.getValue(), node.getDescription(), nodes);
			}
		}

		nodes.add(node);
	}

	private static NodeData createNodeData(int index, int level, String parentId, String parentDesc) {
		return new NodeData(
				parentId + "_" + index,
				LEVELS[level - 1].getCode(),
				parentDesc + "_" + index
		);
	}

	private static boolean isLeaf(int currentLevel, int depth) {
		return (depth + 1) - currentLevel == 0;
	}

	private static void sort(List<NodeWithChildren> nodes) {
		nodes.sort(Comparator.comparing(NodeWithChildren::getLevel).thenComparing(NodeWithChildren::getValue));
		nodes.stream().forEach(node -> node.getChildren().sort(Comparator.comparing(NodeData::getValue)));
	}

}
