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
        final List<I0160Message.ArtHierNode> filteredList = i0160Message.getPayload().getArtHierId().getArtHierNode().stream().filter(ph -> ph.getHierLevel().equalsIgnoreCase("08")).collect(Collectors.toList());
        //TODO - this is just a dummy parser - need to write implementation logic need some java8 functional stuff to relate the child nodes to their parents


        //TODO -  now map the ArtHierNode to a ProductHierarchy object
        productHierarchyList = filteredList.stream().map(x -> createProductHierarchy(x, completeList)).collect(Collectors.toList());
        return productHierarchyList;
    }

    ProductHierarchy createProductHierarchy(final I0160Message.ArtHierNode node, final List<I0160Message.ArtHierNode> completeList) {
        //now use reduce in order to use get the parent Node at level 5
        //TODO - use java8 lambda to do this
        final ArrayList<NodeData> parentNodes = new ArrayList<>();
        I0160Message.ArtHierNode parentNode = node;
        for (int i = 0; i <= 2; i++) {
            parentNode = getParent(completeList,  parentNode.getParentNode());
            parentNodes.add(new NodeData(parentNode.getHierNode(), parentNode.getHierLevel(), parentNode.getArtHierNodeText().getLongText()));
        }
        final ProductHierarchy ph = new ProductHierarchy();
        ph.setDescription(node.getArtHierNodeText().getLongText());
        ph.setValue(node.getHierNode());
        ph.setLevel(node.getHierLevel());
        ph.setParents(parentNodes);  //TODO - add this info from the tree
        return ph;
    }

    //TODO - make this into a lambda that takes in a function as a param - so that we can recurse
    I0160Message.ArtHierNode getParent(final List<I0160Message.ArtHierNode> completeList,  final String parentId) {
        // we want to get the parent at the next level up
        final Optional<I0160Message.ArtHierNode> parentNode = completeList.stream().filter(n -> n.getHierNode().equalsIgnoreCase(parentId)).findFirst();

        I0160Message.ArtHierNode newNode = null;
        if (parentNode.isPresent()) {
            newNode = parentNode.get();
        }

        return newNode;


    }

}
