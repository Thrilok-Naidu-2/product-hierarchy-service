package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.HierarchyLevel;
import com.marksandspencer.dataextract.domain.NodeData;

public class ProductHierarchyTreeFactoryUtils {

	public static final String NODE_ID_BASE = "ID";

	public static final String NODE_DESC_BASE = "nodeDesc";

	public static final HierarchyLevel[] LEVELS = HierarchyLevel.values();

	public static final int DEFAULT_TOP_LEVEL = 1;

	public static final int DEFAULT_DEPTH = LEVELS.length -  1;

	public static NodeData createNodeData(int index, int level, String parentId, String parentDesc) {
		return new NodeData(
				parentId + "_" + index,
				LEVELS[level - 1].getCode(),
				parentDesc + "_" + index
		);
	}

	public static boolean isLeaf(int currentLevel, int depth) {
		return (depth + 1) - currentLevel == 0;
	}

}
