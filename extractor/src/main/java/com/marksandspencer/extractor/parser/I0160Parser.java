package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class I0160Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private CommonUtils commonUtils;

    private static int MAX_NODE_LEVEL;

    private static int MIN_NODE_LEVEL;

    public I0160Parser(int minNodeLevel, int maxNodeLevel) {
        MIN_NODE_LEVEL = minNodeLevel;
        MAX_NODE_LEVEL = maxNodeLevel;
    }


    public List<ProductHierarchy> parse(final I0160Message i0160Message) {
        String childNodeLevel = "0" + String.valueOf(MAX_NODE_LEVEL);

        final List<I0160Message.ArtHierNode> completeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        logger.info("Number of all parsed nodes: " + completeList.size());

        final List<I0160Message.ArtHierNode> childNodeList = i0160Message.getPayload().getArtHierId().getArtHierNode().stream().filter(ph -> getRequiredHierLevel(ph).equalsIgnoreCase(childNodeLevel)).collect(Collectors.toList());
        logger.info("Number of parsed level " + childNodeLevel + " child nodes: " + childNodeList.size());

        final List<ProductHierarchy>  productHierarchyList = childNodeList.stream().map(x -> createProductHierarchyForChild(x, completeList)).collect(Collectors.toList());
        logger.info("Number of created model nodes: " + productHierarchyList.size());

        return productHierarchyList;
    }

    private ProductHierarchy createProductHierarchyForChild(final I0160Message.ArtHierNode node, final List<I0160Message.ArtHierNode> completeList) {
        logger.debug("Creating product hierarchy model node for SAP node: " + node.getHierNode());

        final ArrayList<NodeData> parentNodes = new ArrayList<>();
        I0160Message.ArtHierNode parentNode = node;
        int lowestParentNodeLevel = MIN_NODE_LEVEL - 1 ;
        int highestParentNodeLevel = MAX_NODE_LEVEL - 2 ;

        for (int i = lowestParentNodeLevel ; i <= highestParentNodeLevel; i++) {
            parentNode = getParent(completeList,  parentNode.getParentNode());
            if (parentNode == null) {
                break;  // no parent found so hierarchy cannot complete
            }
            parentNodes.add(new NodeData(getRequiredHierNode(parentNode), getRequiredHierLevel(parentNode), getRequiredHierDesc(parentNode)));
        }
        final ProductHierarchy productHierarchy = new ProductHierarchy();
        productHierarchy.setDescription(getRequiredHierDesc(node));
        productHierarchy.setValue(getRequiredHierNode(node));
        productHierarchy.setLevel(getRequiredHierLevel(node));
        productHierarchy.setParents(parentNodes);

        logger.debug("Created product hierarchy model node: " + productHierarchy.getValue());
        return productHierarchy;
    }

    private I0160Message.ArtHierNode getParent(final List<I0160Message.ArtHierNode> completeList,  final String parentId) {
        final Optional<I0160Message.ArtHierNode> parentNode = completeList.stream().filter(n -> getRequiredHierNode(n).equalsIgnoreCase(parentId)).findFirst();
        return parentNode.orElse(null);
    }

    private String getRequiredHierLevel(final I0160Message.ArtHierNode artHierNode) {
        return (String) commonUtils.requiredFieldConversion(artHierNode.getHierLevel(), "HierarchyLevel");
    }

    private String getRequiredHierNode(final I0160Message.ArtHierNode artHierNode) {
        return (String) commonUtils.requiredFieldConversion(artHierNode.getHierNode(), "HierarchyNode");
    }

    private String getRequiredHierDesc(final I0160Message.ArtHierNode artHierNode) {
        return (String) commonUtils.requiredFieldConversion(artHierNode.getArtHierNodeText().getLongText(), "HierarchyText");
    }
}
