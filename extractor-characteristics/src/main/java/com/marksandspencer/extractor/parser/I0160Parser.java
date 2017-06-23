package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;

import java.util.List;
import java.util.stream.Collectors;

public class I0160Parser {

    public I0160Parser() {

    }

    public List<NodeCharacteristics> parse(final I0160Message i0160Message) {
        final List<I0160Message.ArtHierNode> nodeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        return nodeList.stream().map(node -> buildNodeCharacteristicsFromNode(node)).collect(Collectors.toList());
    }

    private NodeCharacteristics buildNodeCharacteristicsFromNode(I0160Message.ArtHierNode node) {
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setId(node.getHierNode());
        if (node.getArtHierNodeAttributes() != null) {
            List<NodeAttribute> nodeAttributes = node.getArtHierNodeAttributes().stream().map(attributes -> buildNodeAttributeFromAttributes(attributes)).collect(Collectors.toList());
            nodeCharacteristics.setAttributes(nodeAttributes);
        }
        return nodeCharacteristics;
    }

    private NodeAttribute buildNodeAttributeFromAttributes(I0160Message.ArtHierNodeAttributes attributes) {
        NodeAttribute nodeAttribute = new NodeAttribute();
        nodeAttribute.setGroup(attributes.getAttGroup());
        nodeAttribute.setName(attributes.getAttName());
        nodeAttribute.setValue(attributes.getAttValue());
        return nodeAttribute;
    }

}
