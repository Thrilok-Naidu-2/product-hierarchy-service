package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.characteristics.NodeCharacteristics;

public class NodeCharacteristicsDataFactory {

	private static final String NODE_ID_1 = "testNodeId1";

	private static final String NODE_ID_2 = "testNodeId2";

	private static final Boolean NODE_ID_1_STAFF_DISCOUNT = false;

	private static final Boolean NODE_ID_1_GIFT_RECEIPT = false;

	private static final Boolean NODE_ID_2_STAFF_DISCOUNT = true;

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

	private static final String NODE_ATTR_NAME_2_2 = "X";

	private static final String NODE_ATTR_VALUE_2_3 = "YYA10";

	public static NodeCharacteristics createDefaultTestNode() {
		return new NodeCharacteristics(NODE_ID_1, NODE_ID_1_STAFF_DISCOUNT, NODE_ID_1_GIFT_RECEIPT, null, null);
	}

	public static NodeCharacteristics createTestNodeWithWasteDiscountPercentage() {
		return new NodeCharacteristics(NODE_ID_2, NODE_ID_2_STAFF_DISCOUNT, NODE_ID_2_GIFT_RECEIPT, NODE_ID_2_WASTE_DISCOUNT_PERCENT, null);
	}

	public static NodeCharacteristics createTestNodeWithVatTaxCode() {
		return new NodeCharacteristics("G5-T01", NODE_ID_2_STAFF_DISCOUNT, NODE_ID_2_GIFT_RECEIPT, NODE_ID_2_WASTE_DISCOUNT_PERCENT, "1");
	}

}
