package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.characteristics.HospitalityIndicator;
import com.marksandspencer.dataextract.domain.characteristics.NodeAttribute;
import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;

import java.util.ArrayList;
import java.util.List;

public class NodeCharacteristicsDataFactory {

	private static final String NODE_ID_1 = "testNodeId1";

	private static final String NODE_ID_2 = "testNodeId2";

	private static final Boolean NODE_ID_1_GIFT_RECEIPT = false;

	private static final Boolean NODE_ID_2_GIFT_RECEIPT = true;

	private static final String NODE_ID_2_WASTE_DISCOUNT_PERCENT = "50";

	private static final String NODE_ATTR_GROUP_1_1 = "testNodeAttrGroup11";

	private static final String NODE_ATTR_NAME_1_1 = "testNodeAttrName11";

	private static final String NODE_ATTR_VALUE_1_1 = "testNodeAttrValue11";

	private static final String NODE_ATTR_GROUP_1_2 = "testNodeAttrGroup12";

	private static final String NODE_ATTR_NAME_1_2 = "testNodeAttrName12";

	private static final String NODE_ATTR_GROUP_1_3 = "testNodeAttrGroup13";

	private static final String NODE_ATTR_VALUE_1_3 = "testNodeAttrValue13";

	private static final String NODE_ATTR_GROUP_2_1 = "FRD01";

	private static final String NODE_ATTR_NAME_2_2 = "M";

	private static final String NODE_ATTR_VALUE_2_3 = "YYA10";

	private static final String NODE_REPORT_SEQUENCE_NUMBER = "YN";

	public static NodeCharacteristics createDefaultTestNode() {
		List<NodeAttribute> attributes = new ArrayList<>(3);
		addAttribute(attributes, NODE_ATTR_GROUP_1_1, NODE_ATTR_NAME_1_1, NODE_ATTR_VALUE_1_1);
		addAttribute(attributes, NODE_ATTR_GROUP_1_2, NODE_ATTR_NAME_1_2, null);
		addAttribute(attributes, NODE_ATTR_GROUP_1_3, null, NODE_ATTR_VALUE_1_3);
		return new NodeCharacteristics(NODE_ID_1, null, NODE_ID_1_GIFT_RECEIPT, null, null, attributes, null, NODE_REPORT_SEQUENCE_NUMBER);

	}

	public static NodeCharacteristics createDefaultTestNodeWithNodeId(String nodeId) {
		List<NodeAttribute> attributes = new ArrayList<>(3);
		addAttribute(attributes, NODE_ATTR_GROUP_1_1, NODE_ATTR_NAME_1_1, NODE_ATTR_VALUE_1_1);
		addAttribute(attributes, NODE_ATTR_GROUP_1_2, NODE_ATTR_NAME_1_2, null);
		addAttribute(attributes, NODE_ATTR_GROUP_1_3, null, NODE_ATTR_VALUE_1_3);
		return new NodeCharacteristics(nodeId, null, NODE_ID_1_GIFT_RECEIPT, null, null, attributes, null, NODE_REPORT_SEQUENCE_NUMBER);

	}

	public static NodeCharacteristics createTestNodeWithWasteDiscountPercentageAndHospitalityIndicator() {
		List<NodeAttribute> attributes = new ArrayList<>(1);
		addAttribute(attributes, NODE_ATTR_GROUP_2_1, NODE_ATTR_NAME_2_2, NODE_ATTR_VALUE_2_3);
		return new NodeCharacteristics(NODE_ID_2, null, NODE_ID_2_GIFT_RECEIPT, NODE_ID_2_WASTE_DISCOUNT_PERCENT, null, attributes, HospitalityIndicator.HOSPITALITY, NODE_REPORT_SEQUENCE_NUMBER);

	}

	public static NodeCharacteristics createTestNodeWithVatTaxCode() {
		List<NodeAttribute> attributes = new ArrayList<>(1);
		addAttribute(attributes, NODE_ATTR_GROUP_2_1, NODE_ATTR_NAME_2_2, NODE_ATTR_VALUE_2_3);
		return new NodeCharacteristics("G5-T01", null, NODE_ID_2_GIFT_RECEIPT, NODE_ID_2_WASTE_DISCOUNT_PERCENT, "1", attributes, null, NODE_REPORT_SEQUENCE_NUMBER);

	}

	private static void addAttribute(List<NodeAttribute> attributes, String group, String name, String value) {
		NodeAttribute nodeAttribute = new NodeAttribute(group, name, value);
		attributes.add(nodeAttribute);
	}
}
