package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static java.util.stream.Collectors.toList;
import static org.springframework.util.Assert.notNull;

public class I0160Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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
            logger.debug("Setting attributes for node: " + nodeId);

            List<NodeAttribute> nodeAttributes = node.getArtHierNodeAttributes().stream().map(this::buildNodeAttributeFromAttributes).collect(toList());
            nodeCharacteristics.setAttributes(nodeAttributes);
        } else {
            logger.debug("No attribute for node: " + nodeId);
        }
        return nodeCharacteristics;
    }

    private NodeAttribute buildNodeAttributeFromAttributes(I0160Message.ArtHierNodeAttributes attributes) {
        return new NodeAttribute(attributes.getAttGroup(), attributes.getAttName(), attributes.getAttValue());
    }

}
