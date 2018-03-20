package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.LanguageDescription;
import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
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

	private static final String DEFAULT_LANGUAGE_CODE = "EN";

	public I0160Parser(int minNodeLevel, int maxNodeLevel, CommonUtils commonUtils) {
		this.minNodeLevel = minNodeLevel;
		this.maxNodeLevel = maxNodeLevel;
		this.commonUtils = commonUtils;
	}

	public List<ProductHierarchy> parse(final I0160Message i0160Message) {
		String childNodeLevel = "0" + String.valueOf(maxNodeLevel);

		final List<I0160Message.ArtHierNode> completeList = i0160Message.getPayload().getArtHierId().getArtHierNode();
		logger.info("Number of all parsed nodes: " + completeList.size());

		String messageId = retrieveMessageId(i0160Message);

		Instant lastUpdatedSource = retrieveLastUpdatedSource(i0160Message);

		String sourceTransactionId = retrieveSourceTransactionId(i0160Message);


		final List<I0160Message.ArtHierNode> childNodeList = i0160Message.getPayload().getArtHierId().getArtHierNode().stream().filter(ph -> getRequiredHierLevel(ph).equalsIgnoreCase(childNodeLevel)).collect(Collectors.toList());
		logger.info("Number of parsed level " + childNodeLevel + " child nodes: " + childNodeList.size());

		final List<ProductHierarchy> productHierarchyList = childNodeList.stream().map(x -> createProductHierarchyForChild(x, completeList, messageId, lastUpdatedSource, sourceTransactionId)).collect(Collectors.toList());
		logger.info("Number of created model nodes: " + productHierarchyList.size());

		return productHierarchyList;
	}

	private ProductHierarchy createProductHierarchyForChild(final I0160Message.ArtHierNode node, final List<I0160Message.ArtHierNode> completeList, String messageId, Instant lastUpdatedSource, String sourceTransactionId) {
		logger.debug("Creating product hierarchy model node for SAP node: " + node.getHierNode());

		final ArrayList<NodeData> parentNodes = new ArrayList<>();
		I0160Message.ArtHierNode parentNode = node;
		int lowestParentNodeLevel = minNodeLevel - 1;
		int highestParentNodeLevel = maxNodeLevel - 2;

		for (int i = lowestParentNodeLevel; i <= highestParentNodeLevel; i++) {
			parentNode = getParent(completeList, parentNode.getParentNode());
			if (parentNode == null) {
				break;  // no parent found so hierarchy cannot complete
			}
			parentNodes.add(new NodeData(getRequiredHierNode(parentNode), getRequiredHierLevel(parentNode), getRequiredHierDesc(parentNode), getRequiredHierDescs(parentNode)));
		}
		final ProductHierarchy productHierarchy = new ProductHierarchy();
		productHierarchy.setDescriptions(getRequiredHierDescs(node));
		productHierarchy.setDescription(getRequiredHierDesc(productHierarchy.getDescriptions()));
		productHierarchy.setValue(getRequiredHierNode(node));
		productHierarchy.setLevel(getRequiredHierLevel(node));
		productHierarchy.setLastUpdatedSource(lastUpdatedSource);
		productHierarchy.setMessageId(messageId);
		productHierarchy.setSourceTransactionId(sourceTransactionId);
		productHierarchy.setParents(parentNodes);

		logger.debug("Created product hierarchy model node: " + productHierarchy.getValue());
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

	private String getRequiredHierDesc(final I0160Message.ArtHierNode artHierNode) {
		try {
			if (artHierNode.getArtHierNodeTexts().size() == 1 && artHierNode.getArtHierNodeTexts().get(0).getLongText() != null) {
				return artHierNode.getArtHierNodeTexts().get(0).getLongText();
			} else {
				Optional<I0160Message.ArtHierNodeText> enDescription = artHierNode.getArtHierNodeTexts().stream().filter(t -> t.getLangKeyIso().equals(DEFAULT_LANGUAGE_CODE)).findFirst();

				if (enDescription.isPresent() && enDescription.get().getLongText() != null) {
					return enDescription.get().getLongText();
				}
			}
		} catch (NullPointerException e) {
			return LoggingConstants.STRING_NOT_DEFINED;
		}
		return LoggingConstants.STRING_NOT_DEFINED;
	}

	private String getRequiredHierDesc(List<LanguageDescription> productHierarchyDescriptions) {
		if (productHierarchyDescriptions.isEmpty()) {
			return LoggingConstants.STRING_NOT_DEFINED;
		}

		Optional<LanguageDescription> enDescription = productHierarchyDescriptions.stream()
				.filter(description -> description.getLanguage().equals(DEFAULT_LANGUAGE_CODE)).findFirst();

		if (enDescription.isPresent()) {
			return enDescription.get().getDescription();
		} else {
			return LoggingConstants.STRING_NOT_DEFINED;
		}

	}

	private List<LanguageDescription> getRequiredHierDescs(final I0160Message.ArtHierNode artHierNode) {
		List<LanguageDescription> descriptions = new ArrayList<LanguageDescription>();
		for (I0160Message.ArtHierNodeText text : artHierNode.getArtHierNodeTexts()) {
			if (verifyNotNullOrEmpty(text.getLongText())) {
				descriptions.add(new LanguageDescription((String) commonUtils.requiredFieldConversion(text.getLongText(), "HierarchyText"), getLangKeyISO(text)));
			} else {
				descriptions.add(new LanguageDescription(LoggingConstants.STRING_NOT_DEFINED, getLangKeyISO(text)));
			}
		}
		return descriptions;
	}

	private String getLangKeyISO(final I0160Message.ArtHierNodeText artHierNodeText) {
		String langKeyISO = artHierNodeText.getLangKeyIso();
		if (verifyNotNullOrEmpty(langKeyISO)) {
			return langKeyISO;
		} else {
			return LoggingConstants.STRING_SHORT_NOT_DEFINED;
		}

	}

	private boolean verifyNotNullOrEmpty(String text) {
		if (text != null && !text.trim().isEmpty()) {
			return true;
		} else {
			return false;
		}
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
}
