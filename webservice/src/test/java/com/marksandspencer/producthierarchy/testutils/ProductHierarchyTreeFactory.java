package com.marksandspencer.producthierarchy.testutils;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.junit.Assert.assertEquals;
import static org.springframework.util.Assert.isTrue;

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
public class ProductHierarchyTreeFactory {

    private static final String NODE_ID_BASE = "nodeId";

    private static final String NODE_DESC_BASE = "nodeDesc";

    private static final HierarchyLevel[] LEVELS = HierarchyLevel.values();

    private static final int DEFAULT_TOP_LEVEL = 1;

    private static final int DEFAULT_DEPTH = LEVELS.length -  1;

    public static List<ProductHierarchyNode> buildFullTree(int breadth) {

        return buildTree(DEFAULT_TOP_LEVEL, DEFAULT_DEPTH, breadth);
    }

    private static List<ProductHierarchyNode> buildTree(int topLevel, int depth, int breadth) {
        isTrue(topLevel >= 1 && topLevel <= LEVELS.length - 1);
        isTrue((topLevel + depth) <= LEVELS.length);

        List<String[]> fullPathIds = createIds(topLevel, depth, breadth);

        List<ProductHierarchyNode> nodes = fullPathIds.stream().map(fpids -> createBaseNodeWithParents(topLevel, fpids)).collect(toList());

        return nodes;
    }

    private static List<String[]> createIds(int topLevel, int depth, int breadth) {

        int numberOfBaseNodes = Double.valueOf(Math.pow(breadth, depth)).intValue();

        List<String[]> fullPathIds = new ArrayList<>(numberOfBaseNodes);

        String[] idStack = new String[depth + 1];

        createAndAddIds(topLevel, depth, breadth, 0, 1, idStack, fullPathIds);

        return fullPathIds;
    }

    private static void createAndAddIds(int topLevel, int depth, int breadth, int currentDepth, int childIndex, String[] idStack, List<String[]> fullPathIds) {

        if (currentDepth == 0) {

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

    private static ProductHierarchyNode createBaseNodeWithParents(int topLevel, String... ids) {

        List<NodeData> parents = createParents(topLevel, ids);

        ProductHierarchyNode baseNode = createBaseNode(topLevel, ids, parents);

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
        return new NodeData(NODE_ID_BASE + id, LEVELS[level - 1].getCode(), NODE_DESC_BASE + id);
    }

    private static ProductHierarchyNode createBaseNode(int topLevel, String[] ids, List<NodeData> parents) {
        int index = ids.length - 1;
        String id = ids[index];
        int level = topLevel + index;

        return createBaseNode(level, id, parents);
    }

    private static ProductHierarchyNode createBaseNode(int level, String id, List<NodeData> parents) {
        return new ProductHierarchyNode(NODE_ID_BASE + id, LEVELS[level - 1].getCode(), NODE_DESC_BASE + id, parents);
    }

    @Test
    public void selfTest() {
        int topLevel = 1;
        int depth = 7;
        int breadth = 2;
        int numberOfBaseNodes = 128;

        List<String[]> ids = createIds(topLevel, depth  , breadth);
        assertEquals(numberOfBaseNodes, ids.size());

//        System.out.println("ids: ");
//        ids.forEach(arr -> System.out.println(Arrays.toString(arr)));

        List<ProductHierarchyNode> productHierarchyNodes = buildTree(topLevel, depth  , breadth);
        assertEquals(numberOfBaseNodes, productHierarchyNodes.size());

//        System.out.println("productHierarchyNodes: ");
//        productHierarchyNodes.forEach(phn -> System.out.println(phn));

        List<ProductHierarchyNode> fullTree = buildFullTree(2);
        assertEquals(128, fullTree.size());
    }

}
