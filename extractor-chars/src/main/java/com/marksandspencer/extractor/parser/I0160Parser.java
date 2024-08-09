package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.HospitalityIndicator;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.domain.persistence.WasteDiscountPercent;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.Validate.notNull;

/**
 * If curious about where the mapping constants come from look at the get-node-characteristics.schema.json.
 */


public class I0160Parser {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String GRD01 = "GRD01";

    private static final String FRD01 = "FRD01";

    private final CommonUtils commonUtils;

    @Autowired
    private DefaultTaxCodeService defaultTaxCodeService;

    public I0160Parser(CommonUtils commonUtils) {
        this.commonUtils = commonUtils;
    }

    public List<NodeCharacteristics> parse(final I0160Message i0160Message) {
        notNull(i0160Message);

        String messageId = retrieveMessageId(i0160Message);

        Instant lastUpdatedSource = retrieveLastUpdatedSource(i0160Message);

        String sourceTransactionId = retrieveSourceTransactionId(i0160Message);

        final List<I0160Message.ArtHierNode> nodeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
        logger.debug("Number of parsed message nodes: {}", nodeList.size());

        List<NodeCharacteristics> characteristicsNodes = nodeList.stream().map(x -> buildNodeCharacteristicsFromNode(x, messageId, lastUpdatedSource, sourceTransactionId)).collect(Collectors.toList());
        logger.debug("Number of created model nodes: {}", characteristicsNodes.size());

        return characteristicsNodes;
    }

    private NodeCharacteristics buildNodeCharacteristicsFromNode(I0160Message.ArtHierNode node, String messageId, Instant lastUpdatedSource, String sourceTransactionId) {
        String nodeId = node.getHierNode();
        NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristics.setNodeID(nodeId);
        nodeCharacteristics.setMessageId(messageId);
        nodeCharacteristics.setLastUpdatedSource(lastUpdatedSource);
        nodeCharacteristics.setSourceTransactionId(sourceTransactionId);

        if (node.getArtHierNodeAttributes() != null) {
            nodeCharacteristics.setGiftReceipt(isNodeWithGiftReceipt(node));
            nodeCharacteristics.setStaffDiscount(getNodeWithStaffDiscount(node));
            nodeCharacteristics.setWasteDiscountPerc(getNodeWasteDiscountPerc(node));
            nodeCharacteristics.setHospitalityInd(getNodeHospitalityIndicator(node));
            nodeCharacteristics.setReportSeqNr(getReportingSequenceNumber(node));

            if (nodeId.substring(0, 2).equalsIgnoreCase("G5")) {
                nodeCharacteristics.setVatTaxCode(getNodeDefaultTaxCode(nodeId));
            }

            logger.debug("Setting attributes for node: {}", nodeId);
            List<NodeAttribute> nodeAttributes = node.getArtHierNodeAttributes().stream().map(this::buildNodeAttributeFromAttributes).collect(Collectors.toList());
            nodeCharacteristics.setAttributes(nodeAttributes);

        } else {
            logger.debug("No attribute for node: {}", nodeId);
            nodeCharacteristics.setGiftReceipt(false);
            nodeCharacteristics.setStaffDiscount(null);
        }
        return nodeCharacteristics;
    }

    private String getNodeWithStaffDiscount(final I0160Message.ArtHierNode node) {

        //Change below logic

        final I0160Message.ArtHierNodeAttributes nodeAttributes = node.getArtHierNodeAttributes().stream().filter(f -> f.getAttGroup() != null && f.getAttValue() != null)
                .filter(x -> x.getAttGroup().equals(FRD01) || x.getAttGroup().equals(GRD01)).findFirst().orElse(null);

        String staffDiscountIndicator = null;

        if (nodeAttributes != null) {
            staffDiscountIndicator = getStaffDiscountIndicatorFromAttValue(nodeAttributes);
        }

        return staffDiscountIndicator;
    }

    private String getStaffDiscountIndicatorFromAttValue(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        if (nodeAttributes.getAttValue().length() >= 1) {

            return nodeAttributes.getAttValue().substring(0, 1);
        }

        return null;
    }


    private boolean isNodeWithGiftReceipt(final I0160Message.ArtHierNode node) {

        return (node.getArtHierNodeAttributes().stream().filter(x -> x.getAttGroup() != null && x.getAttValue() != null).anyMatch(x -> (x.getAttGroup().equals(GRD01) || x.getAttGroup().equals(FRD01))
                && (x.getAttValue().length() >= 2 && x.getAttValue().charAt(1) == 'Y')));
    }

    private String getNodeWasteDiscountPerc(final I0160Message.ArtHierNode node) {

        final I0160Message.ArtHierNodeAttributes nodeAttributes = node.getArtHierNodeAttributes().stream().filter(f -> f.getAttGroup() != null && f.getAttValue() != null)
                .filter(x -> x.getAttGroup().equals(FRD01)).findFirst().orElse(null);

        String wastePercentValue = null;

        if (nodeAttributes != null) {
            wastePercentValue = getPercentFromAttValue(nodeAttributes);
        }

        return wastePercentValue;
    }

    private String getPercentFromAttValue(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        if (nodeAttributes.getAttValue().length() >= 3) {

            char nodeAttributeValue = nodeAttributes.getAttValue().charAt(2);

            switch (nodeAttributeValue) {
                case 'A':
                    return WasteDiscountPercent.FIFTY_PERCENT.getPercent();
                case 'B':
                    return WasteDiscountPercent.SEVENTY_FIVE_PERCENT.getPercent();
                default:
                    return WasteDiscountPercent.NOT_DEFINED.getPercent();
            }
        }

        return null;
    }

    private String getReportingSequenceNumber(final I0160Message.ArtHierNode node) {

        final I0160Message.ArtHierNodeAttributes nodeAttributes = node.getArtHierNodeAttributes().stream()
                .filter(this::isAttributeGroupWithReportSequenceNumber)
                .findFirst()
                .orElse(null);

        String reportingSequenceNumber = null;

        if (nodeAttributes != null) {
            reportingSequenceNumber = getReportingSequenceNumberFromAttValue(nodeAttributes);
        }

        return reportingSequenceNumber;
    }

    private boolean isAttributeGroupWithReportSequenceNumber(final I0160Message.ArtHierNodeAttributes artHierNodeAttribute) {
        return (artHierNodeAttribute.getAttGroup() != null && artHierNodeAttribute.getAttValue() != null && artHierNodeAttribute.getAttGroup().equals(FRD01));
    }

    private String getReportingSequenceNumberFromAttValue(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        if (nodeAttributes.getAttValue().length() >= 2) {
            return nodeAttributes.getAttValue().substring(0, 2);
        } else {
            logger.warn("Matching attribute value is not found");
        }

        return null;
    }

    private HospitalityIndicator getNodeHospitalityIndicator(final I0160Message.ArtHierNode node) {

        final I0160Message.ArtHierNodeAttributes nodeAttributes = node.getArtHierNodeAttributes().stream().filter(f -> f.getAttGroup() != null && f.getAttValue() != null)
                .filter(x -> x.getAttGroup().equals(FRD01)).findFirst().orElse(null);

        HospitalityIndicator hospitalityIndicator = null;

        if (nodeAttributes != null) {
            hospitalityIndicator = getHospitalityIndicatorFromAttValue(nodeAttributes);
        }

        return hospitalityIndicator;
    }

    private HospitalityIndicator getHospitalityIndicatorFromAttValue(final I0160Message.ArtHierNodeAttributes nodeAttributes) {

        if (nodeAttributes.getAttValue().length() >= 8) {

            char nodeAttributeValue = nodeAttributes.getAttValue().charAt(7);

            switch (nodeAttributeValue) {
                case 'H':
                    return HospitalityIndicator.HOSPITALITY;
                case 'S':
                    return HospitalityIndicator.HYBRID;
                case 'O':
                    return HospitalityIndicator.CORE;
                default:
                    return HospitalityIndicator.NOT_DEFINED;
            }
        }

        return null;
    }

    private String getNodeDefaultTaxCode(String nodeId) {

        try {
            return defaultTaxCodeService.getTaxCodeByNodeId(nodeId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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

    private NodeAttribute buildNodeAttributeFromAttributes(I0160Message.ArtHierNodeAttributes attributes) {
        return new NodeAttribute(attributes.getAttGroup(), attributes.getAttName(), attributes.getAttValue());
    }
}