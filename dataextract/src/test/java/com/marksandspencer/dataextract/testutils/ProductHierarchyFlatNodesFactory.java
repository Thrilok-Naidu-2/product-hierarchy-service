package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.HierarchyLevel;
import com.marksandspencer.dataextract.domain.LanguageDescription;
import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.assertTrue;

//TODO: this is the same factory class that is used in webservice (as ProductHierarchyTreeFactory). Ideally they should be extracted to a common place and reused. But at least they should be maintained together.
/**
 * Creates a symmetric tree of product hierarchy nodes with given topLevel, depth and breadth.<br/>
 * E.g. if topLevel = 1, depth = 3 and breadth = 2, the tree would look like this (showing only the ids):<br/>
 * [_1, _1_1, _1_1_1, _1_1_1_1]<br/>
 * [_1, _1_1, _1_1_1, _1_1_1_2]<br/>
 * [_1, _1_1, _1_1_2, _1_1_2_1]<br/>
 * [_1, _1_1, _1_1_2, _1_1_2_2]<br/>
 * [_1, _1_2, _1_2_1, _1_2_1_1]<br/>
 * [_1, _1_2, _1_2_1, _1_2_1_2]<br/>
 * [_1, _1_2, _1_2_2, _1_2_2_1]<br/>
 * [_1, _1_2, _1_2_2, _1_2_2_2]<br/>
 * <br/>
 * Note: Currently we really use only the topLevel = 1, depth = 7 combination (= 8 level hierarchy).
 */
public class ProductHierarchyFlatNodesFactory {

    public static final String NODE_ID_BASE = "ID";

    public static final String NODE_DESC_BASE = "nodeDesc";

    public static final HierarchyLevel[] LEVELS = HierarchyLevel.values();

    public static final int DEFAULT_TOP_LEVEL = 1;

    public static final int DEFAULT_DEPTH = LEVELS.length -  1;
    
    public static final String DEFAULT_LANGUAGE = "EN";

    public static List<ProductHierarchyNode> buildFullTree(int breadth) {

        return buildTree(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }

    public static List<ProductHierarchyNode> buildTree(int topLevel, int depth, int breadth) {
        assertTrue(topLevel >= 1 && topLevel <= LEVELS.length - 1);
        assertTrue((topLevel + depth) <= LEVELS.length);

        List<String[]> fullPathIdList = createIds(topLevel, depth, breadth);

        List<ProductHierarchyNode> nodes = fullPathIdList.stream().map(fpids -> createBaseNodeWithParents(topLevel, depth, fpids)).collect(toList());

        return nodes;
    }

    public static List<ProductHierarchyNode> buildTreeWithNonBaseLeafNodes(int topLevel, int depth, int breadth) {
        List<ProductHierarchyNode> nodes = buildTree(topLevel, depth, breadth);

        int childNodeIndexToDelete = nodes.size() - 1;
        int parentNodeIndex = childNodeIndexToDelete - Double.valueOf(Math.pow(breadth, depth)).intValue();

        for (int count = 1; count <= breadth; count++) {
            nodes.remove(childNodeIndexToDelete--);
        }

        nodes.get(parentNodeIndex).setLeafNode(true);

        return nodes;
    }

    public static List<ProductHierarchyNode> buildFullTreeWithNonBaseLeafNodes(int breadth) {
        return buildTreeWithNonBaseLeafNodes(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }

    public static List<String[]> createIds(int topLevel, int depth, int breadth) {

        List<String[]> fullPathIdList = new ArrayList<>();

        for (int currentDepth = 0; currentDepth <= depth; currentDepth++) {

            List<String[]> fullPathIds = createIdsForDepth(topLevel, currentDepth, breadth);

            fullPathIdList.addAll(fullPathIds);
        }
        return fullPathIdList;
    }

    public static List<String[]> createIdsForDepth(int topLevel, int depth, int breadth) {

        int numberOfBaseNodes = Double.valueOf(Math.pow(breadth, depth)).intValue();

        List<String[]> fullPathIds = new ArrayList<>(numberOfBaseNodes);

        String[] idStack = new String[depth + 1];

        createAndAddIds(topLevel, depth, breadth, 0, 1, idStack, fullPathIds);

        return fullPathIds;
    }

    private static void createAndAddIds(int topLevel, int depth, int breadth, int currentDepth, int childIndex, String[] idStack, List<String[]> fullPathIds) {

        if (currentDepth == 0 && currentDepth == depth) {

            String topId = getTopId(topLevel);

            idStack[currentDepth] = topId;

            String[] ids = Arrays.copyOf(idStack, idStack.length);

            fullPathIds.add(ids);

        } else if (currentDepth == 0) {

            String topId = getTopId(topLevel);

            idStack[currentDepth] = topId;

            int nextDepth = ++currentDepth;

            for (int nextChildIndex = 1; nextChildIndex <= breadth; nextChildIndex++) {
                createAndAddIds(topLevel, depth, breadth, nextDepth, nextChildIndex, idStack, fullPathIds);
            }

        } else if (currentDepth < depth) {

            String id = getId(idStack[currentDepth - 1], childIndex);

            idStack[currentDepth] = id;

            int nextDepth = ++currentDepth;

            for (int nextChildIndex = 1; nextChildIndex <= breadth; nextChildIndex++) {
                createAndAddIds(topLevel, depth, breadth, nextDepth, nextChildIndex, idStack, fullPathIds);
            }

        } else if (currentDepth == depth) {

            String id = getId(idStack[currentDepth - 1], childIndex);

            idStack[currentDepth] = id;

            String[] ids = Arrays.copyOf(idStack, idStack.length);
            fullPathIds.add(ids);

        } else {
            throw new IllegalStateException();
        }

        idStack[currentDepth] = null;
    }


    private static String getTopId(int topLevel) {
        String topId = "";

        for (int index = 0; index < topLevel; index++) {
            topId = getId(topId, 1);
        }

        return topId;
    }

    private static String getId(String parentId, int currentId) {
        return parentId + "_" + currentId;
    }

    private static ProductHierarchyNode createBaseNodeWithParents(int topLevel, int depth, String... ids) {

        List<NodeData> parents = createParents(topLevel, ids);

        ProductHierarchyNode baseNode = createBaseNode(topLevel, depth, ids, parents);

        return baseNode;
    }

    private static List<NodeData> createParents(int topLevel, String... ids) {
        int numOfParents = ids.length - 1;

        List<NodeData> parents = new ArrayList<>(numOfParents);

        for (int index = numOfParents - 1; index >= 0; index--) {
            String id = ids[index];
            int level = topLevel + index;
            NodeData parent = createParent(level, id);
            parents.add(parent);
        }

        return parents;
    }

    private static NodeData createParent(int level, String id) {
        return new NodeData(NODE_ID_BASE + id, LEVELS[level - 1].getCode(), NODE_DESC_BASE + id,
               Arrays.asList(new LanguageDescription(NODE_DESC_BASE + id, DEFAULT_LANGUAGE)));
    }

    private static ProductHierarchyNode createBaseNode(int topLevel, int depth, String[] ids, List<NodeData> parents) {
        int index = ids.length - 1;
        String id = ids[index];
        int level = topLevel + index;

        return createBaseNode(level, depth, id, parents);
    }

    private static ProductHierarchyNode createBaseNode(int level, int depth, String id, List<NodeData> parents) {
        return new ProductHierarchyNode(NODE_ID_BASE + id, LEVELS[level - 1].getCode(), NODE_DESC_BASE + id,
                Arrays.asList(new LanguageDescription(NODE_DESC_BASE + id, DEFAULT_LANGUAGE)),
                parents, isBaseNode(level, depth));
    }

    private static boolean isBaseNode(final int level, final int depth) {
        return level == (depth + 1);
    }

}
