package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.LanguageDescription;
import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.utils.middleware.domain.DeptDescTranslation;
import com.marksandspencer.utils.middleware.service.DeptDescTranslationService;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.marksandspencer.utils.xstream.converter.CustomStringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


public class I0160Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final int maxNodeLevel;

    private final int minNodeLevel;

    private final CommonUtils commonUtils;

    private DeptDescTranslationService descTranslationService;


    private static final String DEFAULT_LANGUAGE_CODE = "EN";

    public I0160Parser(int minNodeLevel, int maxNodeLevel, CommonUtils commonUtils, DeptDescTranslationService descTranslationService) {
        this.minNodeLevel = minNodeLevel;
        this.maxNodeLevel = maxNodeLevel;
        this.commonUtils = commonUtils;
        this.descTranslationService = descTranslationService;
    }



    public List<ProductHierarchy> parse(final I0160Message i0160Message) {

        final List<I0160Message.ArtHierNode> completeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        logger.debug("Number of all parsed nodes: {}", completeList.size());

        String messageId = retrieveMessageId(i0160Message);

        Instant lastUpdatedSource = retrieveLastUpdatedSource(i0160Message);

        String sourceTransactionId = retrieveSourceTransactionId(i0160Message);

        final List<ProductHierarchy> productHierarchyListComplete = new ArrayList<>();

        for (int nodeLevel = minNodeLevel; nodeLevel <= maxNodeLevel; nodeLevel++) {

            String childNodeLevel = "0" + String.valueOf(nodeLevel);

            final List<I0160Message.ArtHierNode> childNodeList = i0160Message.getPayload().getArtHierId().getArtHierNode().stream().filter(ph -> getRequiredHierLevel(ph).equalsIgnoreCase(childNodeLevel)).collect(Collectors.toList());
            logger.debug("Number of parsed level {} child nodes: {}", childNodeLevel, childNodeList.size());

            final List<ProductHierarchy> productHierarchyList = childNodeList.stream().map(x -> createProductHierarchyForChild(x, completeList, messageId, lastUpdatedSource, sourceTransactionId)).collect(Collectors.toList());
            logger.debug("Number of created model nodes: {}", productHierarchyList.size());

            productHierarchyListComplete.addAll(productHierarchyList);
        }

        return productHierarchyListComplete;
    }

    private ProductHierarchy createProductHierarchyForChild(final I0160Message.ArtHierNode node, final List<I0160Message.ArtHierNode> completeList, String messageId, Instant lastUpdatedSource, String sourceTransactionId) {
        logger.debug("Creating product hierarchy model node for SAP node: {}", node.getHierNode());

        final ArrayList<NodeData> parentNodes = new ArrayList<>();
        I0160Message.ArtHierNode parentNode = node;
        int lowestParentNodeLevel = minNodeLevel - 1;
        int highestParentNodeLevel = maxNodeLevel - 2;

        for (int i = lowestParentNodeLevel; i <= highestParentNodeLevel; i++) {
            parentNode = getParent(completeList, parentNode.getParentNode());
            if (parentNode == null) {
                break;  // no parent found so hierarchy cannot complete
            }
            List<LanguageDescription> descriptions = getRequiredHierDescs(parentNode);
            parentNodes.add(new NodeData(getRequiredHierNode(parentNode), getRequiredHierLevel(parentNode), getRequiredHierDesc(descriptions), descriptions));
        }
        final ProductHierarchy productHierarchy = new ProductHierarchy();
        productHierarchy.setDescriptions(getRequiredHierDescs(node));
        productHierarchy.setDescription(getRequiredHierDesc(productHierarchy.getDescriptions()));
        productHierarchy.setValue(getRequiredHierNode(node));
        productHierarchy.setLevel(getRequiredHierLevel(node));
        productHierarchy.setLeafNode(isLeafNode(node, completeList));
        productHierarchy.setLastUpdatedSource(lastUpdatedSource);
        productHierarchy.setMessageId(messageId);
        productHierarchy.setSourceTransactionId(sourceTransactionId);
        productHierarchy.setParents(parentNodes);

        logger.debug("Created product hierarchy model node: {}", productHierarchy.getValue());
        return productHierarchy;
    }

    private I0160Message.ArtHierNode getParent(final List<I0160Message.ArtHierNode> completeList, final String parentId) {
        final Optional<I0160Message.ArtHierNode> parentNode = completeList.stream().filter(n -> getRequiredHierNode(n).equalsIgnoreCase(parentId)).findFirst();
        return parentNode.orElse(null);
    }

    private String getRequiredHierLevel(final I0160Message.ArtHierNode artHierNode) {
        return (String) commonUtils.requiredFieldConversion(artHierNode.getHierLevel(), "HierarchyLevel");
    }

    private String getRequiredHierNode(final I0160Message.ArtHierNode artHierNode) {
        return (String) commonUtils.requiredFieldConversion(artHierNode.getHierNode(), "HierarchyNode");
    }

    private String getRequiredHierDesc(List<LanguageDescription> productHierarchyDescriptions) {
        String enDescription = productHierarchyDescriptions.stream()
                .filter(description -> description.getLanguage().equals(DEFAULT_LANGUAGE_CODE)).findFirst().map(description -> description.getDescription()).orElse(null);

        return (String) commonUtils.requiredFieldConversion(enDescription, "HierarchyText");
    }

    private List<LanguageDescription> getRequiredHierDescs(final I0160Message.ArtHierNode artHierNode) {
        List<LanguageDescription> descriptions = new ArrayList<LanguageDescription>();

        if (artHierNode.getArtHierNodeTexts() == null || artHierNode.getArtHierNodeTexts().isEmpty()) {
            addDescription(descriptions, null, null);
        } else {
            for (I0160Message.ArtHierNodeText text : artHierNode.getArtHierNodeTexts()) {
                addDescription(descriptions, text.getLongText(), text.getLangKeyIso());
            }
            List<DeptDescTranslation.DeptDescTranslationRecord> recordList = descTranslationService.getDeptTranslationsFromHierarchyId(artHierNode.getHierNode());
            if (recordList != null) {
                for (DeptDescTranslation.DeptDescTranslationRecord langRecord : recordList) {
                    addDescription(descriptions, langRecord.getDescription(), langRecord.getLanguage());
                }
            }
        }
        return descriptions;
    }

    private void addDescription(List<LanguageDescription> descriptions, String description, String langKeyIso) {
        descriptions.add(new LanguageDescription((String) commonUtils.requiredFieldConversion(description, "HierarchyText"), CustomStringConverter.requiredShortStringPopulation(langKeyIso, "LangKeyISO")));
    }

    private String retrieveMessageId(final I0160Message i0160Message) {
        I0160Message.Header header = i0160Message.getHeader();
        String messageId = header != null ? header.getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

    private Instant retrieveLastUpdatedSource(final I0160Message i0160Message) {
        I0160Message.Header header = i0160Message.getHeader();
        String lastUpdatedSource = header != null ? header.getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(lastUpdatedSource, "CreatedTimestamp", Instant.class);
    }

    private String retrieveSourceTransactionId(final I0160Message i0160Message) {
        I0160Message.Header header = i0160Message.getHeader();
        String iDocNum = (header != null && header.getIntegrationExtension() != null) ? i0160Message.getHeader().getIntegrationExtension().getiDocNum() : null;
        return (String) commonUtils.requiredFieldConversion(iDocNum, "IDocNum");
    }

    private boolean isLeafNode(final I0160Message.ArtHierNode artHierNode, final List<I0160Message.ArtHierNode> completeList) {
        return isLevel08Node(artHierNode) || !doesNodeHaveChildNode(artHierNode, completeList);
    }

    private boolean isLevel08Node(final I0160Message.ArtHierNode artHierNode) {
        String maxHierarchyLevel = "0" + String.valueOf(maxNodeLevel);
        return artHierNode.getHierLevel().equals(maxHierarchyLevel);
    }

    private boolean doesNodeHaveChildNode(final I0160Message.ArtHierNode artHierNode, final List<I0160Message.ArtHierNode> completeList) {
        return completeList.stream().anyMatch(n -> (artHierNode.getHierNode() != null && artHierNode.getHierNode().equalsIgnoreCase(n.getParentNode()))
        );
    }
}
