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

            nodeCharacteristics.setGiftReceipt(isNodeWithGiftReceipt(node));
            nodeCharacteristics.setStaffDiscount(isNodeWithStaffDiscount(node));
            nodeCharacteristics.setWasteDiscountPerc(setNodeWasteDiscountPerc(node));

            logger.debug("Setting attributes for node: " + nodeId);

            List<NodeAttribute> nodeAttributes = node.getArtHierNodeAttributes().stream().map(this::buildNodeAttributeFromAttributes).collect(toList());
            nodeCharacteristics.setAttributes(nodeAttributes);
        } else {
            logger.debug("No attribute for node: " + nodeId);
            nodeCharacteristics.setGiftReceipt(false);
            nodeCharacteristics.setStaffDiscount(false);
        }
        return nodeCharacteristics;
    }

    private NodeAttribute buildNodeAttributeFromAttributes(I0160Message.ArtHierNodeAttributes attributes) {
        return new NodeAttribute(attributes.getAttGroup(), attributes.getAttName(), attributes.getAttValue());
    }

    private boolean isNodeWithStaffDiscount(final I0160Message.ArtHierNode node) {

        return node.getArtHierNodeAttributes().stream().filter(x ->  x.getAttGroup() != null && x.getAttValue() != null ).anyMatch(this::isNodeWithStaffDiscountWithMatchingValues);
    }

    private boolean isNodeWithStaffDiscountWithMatchingValues(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        return ((nodeAttributes.getAttGroup().equals(GRD01) && nodeAttributes.getAttValue().charAt(0) == 'S') || (nodeAttributes.getAttGroup().equals(FRD01) && nodeAttributes.getAttValue().charAt(0) == 'Y'));
    }

    private boolean isNodeWithGiftReceipt(final I0160Message.ArtHierNode node) {

        return (node.getArtHierNodeAttributes().stream().filter(x -> x.getAttGroup() != null && x.getAttValue() != null).anyMatch(x -> (x.getAttGroup().equals(GRD01) || x.getAttGroup().equals(FRD01))
                && ( x.getAttValue().length() >= 2 && x.getAttValue().charAt(1) == 'Y')));
    }

    private String setNodeWasteDiscountPerc(final I0160Message.ArtHierNode node) {

        final I0160Message.ArtHierNodeAttributes nodeAttributes = node.getArtHierNodeAttributes().stream().filter(f -> f.getAttGroup() != null && f.getAttValue() != null).filter(x -> x.getAttGroup().equals(FRD01)).findFirst().orElse(null);

        String wastePercentValue = null;

        if (nodeAttributes != null) {
            wastePercentValue = getPercentFromAttValue(nodeAttributes);
        }

        return wastePercentValue;
    }

    private String getPercentFromAttValue(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        String percent = null;

        if (nodeAttributes.getAttValue().length() >= 3) {
            if (nodeAttributes.getAttValue().charAt(2) == 'A') {
                percent = WasteDiscountPercent.FIFTY_PERCENT.getPercent();
            } else if (nodeAttributes.getAttValue().charAt(2) == 'B') {
                percent = WasteDiscountPercent.SEVENTY_FIVE_PERCENT.getPercent();
            }
        }

        return percent;
    }


}
