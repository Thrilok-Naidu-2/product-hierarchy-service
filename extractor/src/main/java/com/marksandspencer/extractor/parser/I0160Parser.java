package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Component
public class I0160Parser {

    public List<ProductHierarchy> parse(final I0160Message i0160Message) {
        final List<ProductHierarchy> productHierarchyList;
        final List<I0160Message.ArtHierNode> completeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        //TODO - externalise the parent and child hierarchy levels - starting position in hierarchy is 8
        final List<I0160Message.ArtHierNode> filteredList = i0160Message.getPayload().getArtHierId().getArtHierNode().stream().filter(ph -> ph.getHierLevel().equalsIgnoreCase("08")).collect(Collectors.toList());

        productHierarchyList = filteredList.stream().map(x -> createProductHierarchy(x, completeList)).collect(Collectors.toList());
        //TODO - get a list of all nodes from database then figure out ones to be deleted
        return productHierarchyList;
    }

    ProductHierarchy createProductHierarchy(final I0160Message.ArtHierNode node, final List<I0160Message.ArtHierNode> completeList) {

        final ArrayList<NodeData> parentNodes = new ArrayList<>();
        I0160Message.ArtHierNode parentNode = node;

        for (int i = 0; i <= 2; i++) {
            parentNode = getParent(completeList,  parentNode.getParentNode());
            parentNodes.add(new NodeData(parentNode.getHierNode(), parentNode.getHierLevel(), parentNode.getArtHierNodeText().getLongText()));
        }
        final ProductHierarchy productHierarchy = new ProductHierarchy();
        productHierarchy.setDescription(node.getArtHierNodeText().getLongText());
        productHierarchy.setValue(node.getHierNode());
        productHierarchy.setLevel(node.getHierLevel());
        productHierarchy.setParents(parentNodes);
        return productHierarchy;
    }

    I0160Message.ArtHierNode getParent(final List<I0160Message.ArtHierNode> completeList,  final String parentId) {
        final Optional<I0160Message.ArtHierNode> parentNode = completeList.stream().filter(n -> n.getHierNode().equalsIgnoreCase(parentId)).findFirst();

        I0160Message.ArtHierNode newNode = null;
        if (parentNode.isPresent()) {
            newNode = parentNode.get();
        }
        return newNode;
    }

}
