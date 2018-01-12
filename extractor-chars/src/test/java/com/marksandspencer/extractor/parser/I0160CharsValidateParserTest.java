package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;

public class I0160CharsValidateParserTest {

	private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/get-node-characteristics.schema.json");

	private I0160Parser i0160UpdateParser = new I0160Parser();

	@Before
	public void setUp() {
		ReflectionTestUtils.setField(i0160UpdateParser, "commonUtils", new CommonUtils());
	}

	/**
	 * If no attributes are set for the node it is still a valid characteristic node, the required values are set to false by default.
	 *
	 * @throws IOException no json found
	 * @throws ProcessingException invalid json
	 */
	@Test
	public void testValidatedProductHierarchy() throws IOException, ProcessingException {
		final I0160Message sapMessage = createI0160Message();
		final List<NodeCharacteristics> nodeCharacteristics = i0160UpdateParser.parse(sapMessage);

		assertTrue(validationJsonUtils.getJsonValidationReport(nodeCharacteristics.get(0)).isSuccess());
		assertEquals(1, nodeCharacteristics.size());
	}

	/*
	For each node, the staff discount and giftReceipt are required. This is covered in the first test.
	 */

	/**
	 * If 3rd char of FRD01 attribute value exists and is not A or B then set enum value to not defined.
	 *
	 * @throws IOException no json found
	 * @throws ProcessingException invalid json
	 */
	@Test
	public void testInvalidWastePercGivesNotDefined() throws IOException, ProcessingException {
		final I0160Message sapMessage = createI0160Message();
		final I0160Message.ArtHierNodeAttributes nodeAttributes = new I0160Message.ArtHierNodeAttributes();
		nodeAttributes.setAttGroup("FRD01");
		// we only care that the third value is not a or b
		nodeAttributes.setAttValue("xxx");
		sapMessage.getPayload().getArtHierId().getArtHierNode().get(0).setArtHierNodeAttributes(Collections.singletonList(nodeAttributes));

		final List<NodeCharacteristics> nodeCharacteristics = i0160UpdateParser.parse(sapMessage);

		System.out.println(nodeCharacteristics.get(0));
		System.out.println(validationJsonUtils.getJsonValidationReport(nodeCharacteristics.get(0)));
		assertTrue(validationJsonUtils.getJsonValidationReport(nodeCharacteristics.get(0)).isSuccess());
		assertEquals(1, nodeCharacteristics.size());
		assertTrue(LoggingConstants.STRING_NOT_DEFINED.equals(nodeCharacteristics.get(0).getWasteDiscountPerc()));
	}

	private static I0160Message createI0160Message() {
		final I0160Message i0160Message = new I0160Message();
		final I0160Message.Payload payload = new I0160Message.Payload();
		final I0160Message.ArtHierId artHierId = new I0160Message.ArtHierId();
		artHierId.setHierId("MS");

		final I0160Message.ArtHierNode artHierNode1 = new I0160Message.ArtHierNode();
		artHierNode1.setHierNode("MS");
		artHierNode1.setArtHierNodeAttributes(Collections.emptyList());

		final List<I0160Message.ArtHierNode> artHierNodeList = new ArrayList<>(1);
		artHierNodeList.add(artHierNode1);

		artHierId.setArtHierNode(artHierNodeList);
		payload.setArtHierId(artHierId);
		i0160Message.setPayload(payload);
		return i0160Message;
	}
}
