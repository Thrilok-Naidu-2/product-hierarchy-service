package com.marksandspencer.dataextract.transformation;

import com.marksandspencer.dataextract.domain.NodeData;
import com.marksandspencer.dataextract.domain.NodeInfo;
import com.marksandspencer.dataextract.domain.NodeWithChildReferences;
import com.marksandspencer.dataextract.domain.NodeWithChildren;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.Validate.notNull;


@Component
public class TreeStitcher {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public NodeWithChildReferences stitchTree(NodeWithChildren topNode, List<NodeWithChildren> allNodes) {
        notNull(topNode);
        notNull(allNodes);

        Map<String, NodeWithChildren> treeNodes = allNodes.stream().collect(Collectors.toMap(n -> getNodeKey(n), Function.identity()));

        return stitchIt(topNode, treeNodes);
    }

    private NodeWithChildReferences stitchIt(NodeWithChildren node, Map<String, NodeWithChildren> treeNodes) {
        List<NodeWithChildReferences> children = new ArrayList<>();

        for (NodeData child : node.getChildren()) {
            NodeWithChildren childNode = treeNodes.get(getNodeKey(child));
            if (childNode != null) {
                NodeWithChildReferences childNodeReference = stitchIt(childNode, treeNodes);
                children.add(childNodeReference);
            } else {
                logger.warn("Could not find node for: {}", getNodeKey(child));
            }
        }

        return new NodeWithChildReferences(
                node,
                children.isEmpty() ? null : children
        );
    }

    private String getNodeKey(NodeInfo node) {
        return "id:" + node.getValue() + ",level:" + node.getLevel();
    }

}
