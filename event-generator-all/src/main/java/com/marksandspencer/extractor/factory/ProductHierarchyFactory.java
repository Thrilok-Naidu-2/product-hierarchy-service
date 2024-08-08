package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.LanguageDescription;
import com.marksandspencer.extractor.domain.NodeData;
import com.marksandspencer.extractor.domain.event.ProductHierarchyNode;

import java.util.ArrayList;
import java.util.List;

public class ProductHierarchyFactory {

    private static final String VALUE = "F2-FD";

    private static final String DESCRIPTION = "Food";

    private static final String LEVEL = "02";

    private static final String PARENT_DESCRIPTION = "Marks and Spencer";

    private static final String PARENT_VALUE = "MS";

    private static final String PARENT_LEVEL = "01";

    public static ProductHierarchyNode getProductHierarchy() {
        ProductHierarchyNode productHierarchyNode = new ProductHierarchyNode();
        productHierarchyNode.setValue(VALUE);
        final List<NodeData> parents = new ArrayList<>();
        NodeData parentNodeDate = new NodeData();
        parentNodeDate.setDescription(PARENT_DESCRIPTION);
        parentNodeDate.setValue(PARENT_VALUE);
        parentNodeDate.setLevel(PARENT_LEVEL);
        LanguageDescription parentLanguageDescription = new LanguageDescription();
        parentLanguageDescription.setDescription("Marks and Spencer");
        parentLanguageDescription.setLanguage("EN");
        List<LanguageDescription> parentLanguageDescriptions = new ArrayList<>();
        parentLanguageDescriptions.add(parentLanguageDescription);
        parentNodeDate.setDescriptions(parentLanguageDescriptions);
        parents.add(parentNodeDate);
        productHierarchyNode.setParents(parents);
        LanguageDescription languageDescription = new LanguageDescription();
        parentLanguageDescription.setDescription("Food");
        parentLanguageDescription.setLanguage("EN");
        List<LanguageDescription> languageDescriptions = new ArrayList<>();
        languageDescriptions.add(languageDescription);
        productHierarchyNode.setDescriptions(languageDescriptions);
        productHierarchyNode.setLevel(LEVEL);
        productHierarchyNode.setDescription(DESCRIPTION);
        return productHierarchyNode;
    }
}
