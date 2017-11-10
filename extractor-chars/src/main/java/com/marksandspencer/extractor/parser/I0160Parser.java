package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.domain.persistence.WasteDiscountPercent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.springframework.util.Assert.notNull;

public class I0160Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String GRD01 = "GRD01";

    private static final String FRD01 = "FRD01";

    public List<NodeCharacteristics> parse(final I0160Message i0160Message) {
        notNull(i0160Message);

        final List<I0160Message.ArtHierNode> nodeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        logger.info("Number of parsed message nodes: " + nodeList.size());

        List<NodeCharacteristics> characteristicsNodes = nodeList.stream().map(this::buildNodeCharacteristicsFromNode).collect(toList());
        logger.info("Number of created model nodes: " + characteristicsNodes.size());

        return characteristicsNodes;
    }

    private NodeCharacteristics buildNodeCharacteristicsFromNode(I0160Message.ArtHierNode node) {
        String nodeId = node.getHierNode();
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setId(nodeId);

        if (node.getArtHierNodeAttributes() != null) {

            nodeCharacteristics.setGiftReceipt(setGiftReceipt(node));
            nodeCharacteristics.setStaffDiscount(setStaffDiscount(node));
            nodeCharacteristics.setWasteDiscountPerc(setWasteDiscountPerc(node));

            logger.debug("Setting attributes for node: " + nodeId);

            List<NodeAttribute> nodeAttributes = node.getArtHierNodeAttributes().stream().map(this::buildNodeAttributeFromAttributes).collect(toList());
            nodeCharacteristics.setAttributes(nodeAttributes);
        } else {
            logger.debug("No attribute for node: " + nodeId);
            nodeCharacteristics.setGiftReceipt(false);
            nodeCharacteristics.setStaffDiscount(false);
            nodeCharacteristics.setWasteDiscountPerc("");
        }
        return nodeCharacteristics;
    }

    private NodeAttribute buildNodeAttributeFromAttributes(I0160Message.ArtHierNodeAttributes attributes) {
        return new NodeAttribute(attributes.getAttGroup(), attributes.getAttName(), attributes.getAttValue());
    }

    private Boolean setStaffDiscount(I0160Message.ArtHierNode node) {
        Boolean staffDiscount = false;
        final List<I0160Message.ArtHierNodeAttributes> artHierNodeAttributes = node.getArtHierNodeAttributes().stream().filter(a -> a.getAttValue() != null).collect(toList());
        if (artHierNodeAttributes.stream().anyMatch(x -> x.getAttGroup().equals(GRD01) && x.getAttValue().charAt(0) == 'S')) {
            staffDiscount = true;
        } else if (artHierNodeAttributes.stream().anyMatch(x -> x.getAttGroup().equals(FRD01) && x.getAttValue().charAt(0) == 'Y')) {
            staffDiscount = true;
        }

        return staffDiscount;
    }

    private Boolean setGiftReceipt(I0160Message.ArtHierNode node) {
        
        return  (node.getArtHierNodeAttributes().stream().filter(a -> a.getAttValue() != null).anyMatch(x -> (x.getAttGroup().equals(GRD01) || x.getAttGroup().equals(FRD01))
                && x.getAttValue().charAt(1) == 'Y'));
    }

    private String setWasteDiscountPerc(I0160Message.ArtHierNode node) {

        String percent = null;
        final List<I0160Message.ArtHierNodeAttributes> artHierNodeAttributes = node.getArtHierNodeAttributes().stream().filter(a -> a.getAttValue() != null).collect(toList());

        if (artHierNodeAttributes.stream().anyMatch(x -> x.getAttGroup().equals(FRD01) && x.getAttValue().charAt(2) == 'A')) {
            percent = WasteDiscountPercent.FIFTY_PERCENT.getPercent();
        } else if (artHierNodeAttributes.stream().anyMatch(x -> x.getAttGroup().equals(FRD01) && x.getAttValue().charAt(2) == 'B')) {
            percent = WasteDiscountPercent.SEVENTY_FIVE_PERCENT.getPercent();
        } else {
            logger.error("Invalid value exist for WasteDiscountPercent for the Node: " + node.getHierNode());
        }
        return percent;
    }
}
