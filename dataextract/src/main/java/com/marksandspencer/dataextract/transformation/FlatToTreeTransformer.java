package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import com.marksandspencer.dataextract.service.PostQueryEntityProcessor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import static java.util.Collections.emptyList;

@Component
public class FlatToTreeTransformer implements PostQueryEntityProcessor<ProductHierarchyNode, List<NodeWithChildren>> {

    @Override
    public List<NodeWithChildren> process(final List<ProductHierarchyNode> flatNodes) {
        if (flatNodes == null) {
            return emptyList();
        }

        ConcurrentMap<String, NodeWithChildren> treeNodes = new ConcurrentHashMap<>();

        flatNodes.parallelStream().flatMap(this::getTreeNodesFromFlatNode).forEach(treeNode -> merge(treeNodes, treeNode));

        ArrayList<NodeWithChildren> orderedTreeNodes = getOrderedTreeNodes(treeNodes.values());

        return orderedTreeNodes;
    }

    private Stream<NodeWithChildren> getTreeNodesFromFlatNode(ProductHierarchyNode flatNode) {

        List<NodeData> allNodesDataInOrder = breakUpFlatNodeToLevelOrderedNodeData(flatNode);

        List<NodeWithChildren> treeNodes = new ArrayList<>();

        for (int i = 0; i < allNodesDataInOrder.size(); i++) {
            NodeData parent = allNodesDataInOrder.get(i);

            List<NodeData> children = new ArrayList<>();
            if (i > 0) {
                children.add(allNodesDataInOrder.get(i - 1));
            }

            NodeWithChildren treeNode = new NodeWithChildren(parent, children);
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

    private void merge(ConcurrentMap<String, NodeWithChildren> treeNodes, NodeWithChildren newNode) {

        NodeWithChildren existingNode = treeNodes.putIfAbsent(getNodeKey(newNode), newNode);

        if (existingNode != null) {
            newNode.getChildren().forEach(c -> addChildSync(existingNode, c));
        }
    }

    private void addChildSync(NodeWithChildren targetNode, NodeData child) {
        synchronized (targetNode) {
            List<NodeData> children = targetNode.getChildren();
            if (!children.contains(child)) {
                children.add(child);
            }
        }
    }

    private String getNodeKey(NodeWithChildren node) {
        return "id:" + node.getValue() + ",level:" + node.getLevel();
    }

    /**
     * Sorting the nodes and children of the nodes by level and value (in this order).
     * This was not part of the original requirement but was added for better user experience and easier testing.
     */
    private ArrayList<NodeWithChildren> getOrderedTreeNodes(Collection<NodeWithChildren> treeNodes) {

        ArrayList<NodeWithChildren> orderedTreeNodes = new ArrayList<>(treeNodes);

        orderedTreeNodes.sort(Comparator.comparing(NodeWithChildren::getLevel).thenComparing(NodeWithChildren::getValue));

        orderedTreeNodes.forEach(node -> node.getChildren().sort(Comparator.comparing(NodeData::getValue)));

        return orderedTreeNodes;
    }
}
