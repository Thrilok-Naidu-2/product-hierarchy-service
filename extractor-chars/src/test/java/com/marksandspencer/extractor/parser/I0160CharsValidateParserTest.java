package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.HospitalityIndicator;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class I0160CharsValidateParserTest {

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/get-node-characteristics.schema.json");

    @Mock
    private DefaultTaxCodeService defaultTaxCodeService;

    @InjectMocks
    private I0160Parser i0160UpdateParser = new I0160Parser(new CommonUtils());

    public static final String LAST_UPDATED_SOURCE = "2016-12-07T17:41:36";

    public static final String MESSAGE_ID = "66426b1cbca411e68d9600001a66643e01";

    public static final String SOURCE_TRANSACTION_ID = "0000000636165327";

    public static final String NOT_DEFINED_MESSAGE_ID = "NotDefined";

    public static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00";

    public static final String NOT_DEFINED_SOURCE_TRANSACTION_ID = "NotDefined";

    public static final String NODE_ID = "MS";

    public static final String FRD01 = "FRD01";

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * If no attributes are set for the node it is still a valid characteristic node, the required values are set to false by default.
     *
     * @throws IOException no json found
     * @throws ProcessingException invalid json
     */
    @Test
    public void testValidatedProductHierarchy() throws IOException, ProcessingException, Exception {
        when(defaultTaxCodeService.contains(NODE_ID)).thenReturn(true);
        when(defaultTaxCodeService.getTaxCodeByNodeId(NODE_ID)).thenReturn("1");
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
        nodeAttributes.setAttGroup(FRD01);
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

    @Test
    public void testParseWhenHeaderAuditDataIsPresent() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.Header header = buildHeaderWithAuditData();
        sapMessage.setHeader(header);
        final List<NodeCharacteristics> nodeCharacteristics = i0160UpdateParser.parse(sapMessage);

        assertHeaderAuditData(nodeCharacteristics.get(0), MESSAGE_ID, LAST_UPDATED_SOURCE, SOURCE_TRANSACTION_ID);
    }

    @Test
    public void testParseWhenHeaderAuditDataIsMissing() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.Header header = buildHeaderWithoutAuditData();
        sapMessage.setHeader(header);
        final List<NodeCharacteristics> nodeCharacteristics = i0160UpdateParser.parse(sapMessage);

        assertHeaderAuditData(nodeCharacteristics.get(0), NOT_DEFINED_MESSAGE_ID, NOT_DEFINED_LAST_UPDATED_SOURCE, NOT_DEFINED_SOURCE_TRANSACTION_ID);
    }

    public void assertHeaderAuditData(NodeCharacteristics nodeCharacteristics, String messageId, String lastUpdatedSource, String sourceTransactionId) {

        assertEquals(nodeCharacteristics.getMessageId(), messageId);
        assertEquals(nodeCharacteristics.getLastUpdatedSource(), Instant.parse(lastUpdatedSource + "Z"));
        assertEquals(nodeCharacteristics.getSourceTransactionId(), sourceTransactionId);
        assertNull(nodeCharacteristics.getLastUpdated());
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

    public static I0160Message.Header buildHeaderWithAuditData() {
        final I0160Message.Header header = new I0160Message.Header();
        final I0160Message.IntegrationExtension integrationExtension = new I0160Message.IntegrationExtension();
        integrationExtension.setiDocNum(SOURCE_TRANSACTION_ID);
        header.setIntegrationExtension(integrationExtension);
        final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
        header.setCreatedAt(LAST_UPDATED_SOURCE);
        header.setMessageId(MESSAGE_ID);
        header.getIntegrationExtension().setiDocNum(SOURCE_TRANSACTION_ID);
        return header;
    }

    public static I0160Message.Header buildHeaderWithoutAuditData() {
        final I0160Message.Header header = new I0160Message.Header();
        header.setCreatedAt(null);
        header.setMessageId(null);
        final I0160Message.IntegrationExtension integrationExtension = new I0160Message.IntegrationExtension();
        integrationExtension.setiDocNum(null);
        header.setIntegrationExtension(integrationExtension);
        return header;
    }

    @Test
    public void testSetHospitalityIndForValidAttValue() throws IOException, ProcessingException {
        validateHospitalityIndicator("xxxxxxxH", HospitalityIndicator.HOSPITALITY);
        validateHospitalityIndicator("xxxxxxxS", HospitalityIndicator.HYBRID);
        validateHospitalityIndicator("xxxxxxxO", HospitalityIndicator.CORE);
        validateHospitalityIndicator("xxxxxxxA", HospitalityIndicator.NOT_DEFINED);
    }

    @Test
    public void testSetNullHospitalityIndForMissingValidAttValue() throws IOException, ProcessingException {
        validateHospitalityIndicator("xxxxxxx", null);
        validateHospitalityIndicator(null, null);
    }

    private void validateHospitalityIndicator(final String inputAttValue, final HospitalityIndicator expectedHospitalityIndicator) throws IOException, ProcessingException {
        final List<NodeCharacteristics> nodeCharacteristics = processNodeCharacteristics(inputAttValue);

        assertTrue(validationJsonUtils.getJsonValidationReport(nodeCharacteristics.get(0)).isSuccess());
        assertEquals(1, nodeCharacteristics.size());
        assertEquals(expectedHospitalityIndicator, nodeCharacteristics.get(0).getHospitalityInd());
    }

    @Test
    public void testSetStaffIndicatorValidAttValue() throws IOException, ProcessingException {
        validateStaffDiscountIndicator("Z", "Z");

    }

    private void validateStaffDiscountIndicator(final String inputAttValue, final String expectedStaffDiscountIndicator) throws IOException, ProcessingException {
        final List<NodeCharacteristics> nodeCharacteristics = processNodeCharacteristics(inputAttValue);

        assertTrue(validationJsonUtils.getJsonValidationReport(nodeCharacteristics.get(0)).isSuccess());
        assertEquals(1, nodeCharacteristics.size());
        assertEquals(expectedStaffDiscountIndicator, nodeCharacteristics.get(0).getStaffDiscount());
    }

    private List<NodeCharacteristics> processNodeCharacteristics(String inputAttValue) {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.ArtHierNodeAttributes nodeAttributes = new I0160Message.ArtHierNodeAttributes();
        nodeAttributes.setAttGroup(FRD01);
        nodeAttributes.setAttValue(inputAttValue);
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(0).setArtHierNodeAttributes(Collections.singletonList(nodeAttributes));

        return i0160UpdateParser.parse(sapMessage);
    }
}
