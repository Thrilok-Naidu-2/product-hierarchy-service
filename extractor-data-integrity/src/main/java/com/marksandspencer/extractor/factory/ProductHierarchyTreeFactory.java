package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.constants.HierarchyLevel;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.stream.Collectors.toList;

public class ProductHierarchyTreeFactory {

    public static final String NODE_ID_BASE = "ID";

    public static final HierarchyLevel[] LEVELS = HierarchyLevel.values();

    public static final String SOURCE_TRANSACTION_ID = "0000001261199271";

    public static List<ProductHierarchy> buildProductHierarchyNodes(int topLevel, int depth, int breadth) {
        List<String[]> fullPathIdList = createIds(1, 7, 2);
        List<ProductHierarchy> productHierarchies = fullPathIdList.stream().map(fpids -> createBaseNodeWithParents(1, fpids)).collect(toList());
        return productHierarchies;
    }

    private static ProductHierarchy createBaseNodeWithParents(int topLevel, String... ids) {
        ProductHierarchy node = createBaseNode(topLevel, ids);
        return node;
    }

    private static ProductHierarchy createBaseNode(int topLevel, String[] ids) {
        int index = ids.length - 1;
        String id = ids[index];
        int level = topLevel + index;
        return createBaseNode(level, id);
    }

    private static ProductHierarchy createBaseNode(int level, String id) {
        return new ProductHierarchy(NODE_ID_BASE + id, LEVELS[level - 1].getCode(), SOURCE_TRANSACTION_ID);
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
}