package com.marksandspencer.extractor.parser;

import com.github.fge.jsonschema.core.exceptions.ProcessingException;
import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.domain.DeptDescTranslation;
import com.marksandspencer.utils.middleware.service.DeptDescTranslationService;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class I0160ValidateParserTest {

    @Mock
    private DeptDescTranslationService descTranslationService;

    private ValidationJsonUtils validationJsonUtils = new ValidationJsonUtils("resource:/contract/raml/responses/node-data.schema.json");

    @InjectMocks
    private I0160Parser i0160UpdateParser = new I0160Parser(1, 3, new CommonUtils(), descTranslationService);

    public static final String LAST_UPDATED_SOURCE = "2016-12-07T17:41:36";

    public static final String MESSAGE_ID = "66426b1cbca411e68d9600001a66643e01";

    public static final String SOURCE_TRANSACTION_ID = "0000000636165327";

    public static final String NOT_DEFINED_MESSAGE_ID = "NotDefined";

    public static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00";

    public static final String NOT_DEFINED_SOURCE_TRANSACTION_ID = "NotDefined";

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testValidatedProductHierarchy() throws IOException, ProcessingException {

        final I0160Message sapMessage = createI0160Message();
        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(0)).isSuccess());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(1)).isSuccess());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(1).getParents().get(0)).isSuccess());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2).getParents().get(0)).isSuccess());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2).getParents().get(1)).isSuccess());
    }

    @Test
    public void testValidateLanguage() {
        final I0160Message sapMessage = createI0160Message();
        when(descTranslationService.getDeptTranslationsFromHierarchyId(anyString())).thenReturn(createDepResponse());
        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);
        assertEquals("FR", resultProductHierarchyList.get(0).getDescriptions().get(1).getDescription());
        assertEquals("DEGUI ACC ENF", resultProductHierarchyList.get(0).getDescriptions().get(1).getLanguage());
    }

    /*
    For each node, the level, value and description are required.
     */

    /**
     * If the level is null, set it to the NotDefined constant.
     */
    @Test
    public void testRequiredParentLevelValidationProductHierarchy() {
        final I0160Message sapMessage = createI0160Message();
        // this is the top most node, aka the final parent in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(0).setHierLevel(null);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(0).getParents().get(0).getLevel());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(1).getParents().get(1).getLevel());
        // The current schema has set an array of specific levels which does not include the NotDefined constant.
        // This is because the schema is for the outwards bound of results, and if the level never matches it shouldn't be saved into the database in the first place.
        // assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(0).getParents().get(1)).isSuccess());
    }

    /**
     * All available parent hierarchy levels should be present, even if it does not have children till level 08
     * This is expected behaviour.
     */
    @Test
    public void testParentLevelHierarchyNodesPresentIfLowerLevelNodesNotPresent() {
        final I0160Message sapMessage = createI0160Message();
        // this is the lowest node, aka the child in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().remove(2);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(2, resultProductHierarchyList.size());
    }

    /**
     *    All nodes at any level that do not have a child node should be parsed with leafNode flag set as true.
     *    And nodes at any level that does have a child node should be parsed with leafNode flag set as false.
     */
    @Test
    public void testIfTheLeafNodeFlagIsSetCorrectly() {
        final I0160Message sapMessage = createI0160Message();

        final I0160Message.ArtHierNode artHierNode = new I0160Message.ArtHierNode();
        artHierNode.setHierLevel("02");
        artHierNode.setHierNode("G2-GM");

        sapMessage.getPayload().getArtHierId().getArtHierNode().add(artHierNode);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(4, resultProductHierarchyList.size());
        assertFalse(resultProductHierarchyList.get(0).isLeafNode());
        assertFalse(resultProductHierarchyList.get(1).isLeafNode());
        assertTrue(resultProductHierarchyList.get(2).isLeafNode());
        assertTrue(resultProductHierarchyList.get(3).isLeafNode());
    }

    /**
     * This test shows that if a parent is missing the node value it is ignored and not applied to the hierarchy.
     *
     * @throws IOException
     *         file not found
     * @throws ProcessingException
     *         json error
     */
    @Test
    public void testRequiredParentValueValidationProductHierarchy() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        // this is the top most node, aka the final parent in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(0).setHierNode(null);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(1, resultProductHierarchyList.get(2).getParents().size());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
    }

    /**
     * This test shows that if a parent is missing the node value it is ignored and not applied to the hierarchy.
     *
     * @throws IOException
     *         file not found
     * @throws ProcessingException
     *         json error
     */
    @Test
    public void testRequiredChildValueValidationProductHierarchy() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        // this is the lowest node, aka the child in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setHierNode(null);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getValue());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
    }

    @Test
    public void testRequiredParentDescriptionValidationProductHierarchy() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        // this is the top most node, aka the final parent in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).getArtHierNodeTexts().get(0).setLongText(null);
        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(0).getDescription());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(0)).isSuccess());
    }

    @Test
    public void testRequiredChildDescriptionValidationProductHierarchy() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        // this is the lowest node, aka the child in the resulting list
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(0).getArtHierNodeTexts().get(0).setLongText(null);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getParents().get(1).getDescription());
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2).getParents().get(1)).isSuccess());
    }

    @Test
    public void testValidDescriptionsWithMultipleEntries() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.ArtHierNodeText artHierNodeTextEn = new I0160Message.ArtHierNodeText();
        artHierNodeTextEn.setLongText("Meat Fish & Deli");
        artHierNodeTextEn.setLangKeyIso("EN");
        final I0160Message.ArtHierNodeText artHierNodeTextFr = new I0160Message.ArtHierNodeText();
        artHierNodeTextFr.setLongText("DescriptionFr");
        artHierNodeTextFr.setLangKeyIso("FR");
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setArtHierNodeTexts(Arrays.asList(artHierNodeTextEn, artHierNodeTextFr));

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertEquals(2, resultProductHierarchyList.get(2).getDescriptions().size());
        assertEquals(artHierNodeTextEn.getLongText(), resultProductHierarchyList.get(2).getDescriptions().get(0).getDescription());
        assertEquals(artHierNodeTextEn.getLangKeyIso(), resultProductHierarchyList.get(2).getDescriptions().get(0).getLanguage());
        assertEquals(artHierNodeTextFr.getLongText(), resultProductHierarchyList.get(2).getDescriptions().get(1).getDescription());
        assertEquals(artHierNodeTextFr.getLangKeyIso(), resultProductHierarchyList.get(2).getDescriptions().get(1).getLanguage());
        assertEquals(artHierNodeTextEn.getLongText(), resultProductHierarchyList.get(2).getDescription());


    }

    @Test
    public void testDescriptionsWithMissingAndNullLanguageCodes() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.ArtHierNodeText artHierNodeTextEn = new I0160Message.ArtHierNodeText();
        artHierNodeTextEn.setLongText("Meat Fish & Deli");
        artHierNodeTextEn.setLangKeyIso("   ");
        final I0160Message.ArtHierNodeText artHierNodeTextFr = new I0160Message.ArtHierNodeText();
        artHierNodeTextFr.setLongText("DescriptionFr");
        artHierNodeTextFr.setLangKeyIso(null);
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setArtHierNodeTexts(Arrays.asList(artHierNodeTextEn, artHierNodeTextFr));

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertEquals(2, resultProductHierarchyList.get(2).getDescriptions().size());
        assertEquals(artHierNodeTextEn.getLongText(), resultProductHierarchyList.get(2).getDescriptions().get(0).getDescription());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductHierarchyList.get(2).getDescriptions().get(0).getLanguage());
        assertEquals(artHierNodeTextFr.getLongText(), resultProductHierarchyList.get(2).getDescriptions().get(1).getDescription());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductHierarchyList.get(2).getDescriptions().get(1).getLanguage());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescription());

    }

    @Test
    public void testDescriptionsWithEmptyDescription() throws IOException, ProcessingException {
        I0160Message sapMessage = createI0160Message();
        final I0160Message.ArtHierNodeText artHierNodeTextEn = new I0160Message.ArtHierNodeText();
        artHierNodeTextEn.setLongText("  ");
        artHierNodeTextEn.setLangKeyIso("EN");
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setArtHierNodeTexts(Arrays.asList(artHierNodeTextEn));

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertEquals(1, resultProductHierarchyList.get(2).getDescriptions().size());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescriptions().get(0).getDescription());
        assertEquals(artHierNodeTextEn.getLangKeyIso(), resultProductHierarchyList.get(2).getDescriptions().get(0).getLanguage());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescription());

    }

    @Test
    public void testDescriptionsWithNullList() throws IOException, ProcessingException {
        I0160Message sapMessage = createI0160Message();
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setArtHierNodeTexts(null);

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertEquals(1, resultProductHierarchyList.get(2).getDescriptions().size());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescriptions().get(0).getDescription());
        assertEquals(LoggingConstants.STRING_SHORT_NOT_DEFINED, resultProductHierarchyList.get(2).getDescriptions().get(0).getLanguage());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescription());

    }

    @Test
    public void testDescriptionsWithNoDefaultLanguageCode() throws IOException, ProcessingException {
        I0160Message sapMessage = createI0160Message();
        final I0160Message.ArtHierNodeText artHierNodeTextFr = new I0160Message.ArtHierNodeText();
        artHierNodeTextFr.setLongText("DescriptionFr");
        artHierNodeTextFr.setLangKeyIso("FR");
        sapMessage.getPayload().getArtHierId().getArtHierNode().get(2).setArtHierNodeTexts(Arrays.asList(artHierNodeTextFr));

        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);
        assertTrue(validationJsonUtils.getJsonValidationReport(resultProductHierarchyList.get(2)).isSuccess());
        assertEquals(1, resultProductHierarchyList.get(2).getDescriptions().size());
        assertEquals(artHierNodeTextFr.getLongText(), resultProductHierarchyList.get(2).getDescriptions().get(0).getDescription());
        assertEquals(artHierNodeTextFr.getLangKeyIso(), resultProductHierarchyList.get(2).getDescriptions().get(0).getLanguage());
        assertEquals(LoggingConstants.STRING_NOT_DEFINED, resultProductHierarchyList.get(2).getDescription());


    }

    @Test
    public void testParseWhenHeaderAuditDataIsPresent() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.Header header = buildHeaderWithAuditData();
        sapMessage.setHeader(header);
        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertHeaderAuditData(resultProductHierarchyList.get(0), MESSAGE_ID, LAST_UPDATED_SOURCE, SOURCE_TRANSACTION_ID);
    }

    @Test
    public void testParseWhenHeaderAuditDataIsMissing() throws IOException, ProcessingException {
        final I0160Message sapMessage = createI0160Message();
        final I0160Message.Header header = buildHeaderWithoutAuditData();
        sapMessage.setHeader(header);
        final List<ProductHierarchy> resultProductHierarchyList = i0160UpdateParser.parse(sapMessage);

        assertHeaderAuditData(resultProductHierarchyList.get(0), NOT_DEFINED_MESSAGE_ID, NOT_DEFINED_LAST_UPDATED_SOURCE, NOT_DEFINED_SOURCE_TRANSACTION_ID);
    }

    public void assertHeaderAuditData(ProductHierarchy productHierarchy, String messageId, String lastUpdatedSource, String sourceTransactionId) {

        assertEquals(productHierarchy.getMessageId(), messageId);
        assertEquals(productHierarchy.getLastUpdatedSource(), Instant.parse(lastUpdatedSource + "Z"));
        assertEquals(productHierarchy.getSourceTransactionId(), sourceTransactionId);
        assertNull(productHierarchy.getLastUpdated());
    }

    public static List<DeptDescTranslation.DeptDescTranslationRecord> createDepResponse() {
        DeptDescTranslation.DeptDescTranslationRecord deptDescTranslationRecord = new DeptDescTranslation.DeptDescTranslationRecord();
        deptDescTranslationRecord.setLanguage("DEGUI ACC ENF");
        deptDescTranslationRecord.setDescription("FR");
        List<DeptDescTranslation.DeptDescTranslationRecord> deptDescTranslationRecordList = new ArrayList<DeptDescTranslation.DeptDescTranslationRecord>();
        deptDescTranslationRecordList.add(deptDescTranslationRecord);
        return deptDescTranslationRecordList;
    }

    private static I0160Message createI0160Message() {
        final I0160Message i0160Message = new I0160Message();
        final I0160Message.Payload payload = new I0160Message.Payload();
        final I0160Message.ArtHierId artHierId = new I0160Message.ArtHierId();
        artHierId.setHierId("MS");

        final I0160Message.ArtHierNode artHierNode1 = new I0160Message.ArtHierNode();
        artHierNode1.setHierLevel("01");
        artHierNode1.setHierNode("MS");
        final I0160Message.ArtHierNodeText artHierNodeText1 = new I0160Message.ArtHierNodeText();
        artHierNodeText1.setLongText("Marks and Spencer");
        artHierNode1.setArtHierNodeTexts(Arrays.asList(artHierNodeText1));
        final I0160Message.ArtHierNode artHierNode2 = new I0160Message.ArtHierNode();
        artHierNode2.setHierLevel("02");
        artHierNode2.setHierNode("F2-FD");
        artHierNode2.setParentNode("MS");
        final I0160Message.ArtHierNodeText artHierNodeText2 = new I0160Message.ArtHierNodeText();
        artHierNodeText2.setLongText("Food");
        artHierNodeText2.setLangKeyIso("ES");
        artHierNode2.setArtHierNodeTexts(Arrays.asList(artHierNodeText2));

        final I0160Message.ArtHierNode artHierNode3 = new I0160Message.ArtHierNode();
        artHierNode3.setHierLevel("03");
        artHierNode3.setHierNode("F3-EX01");
        artHierNode3.setParentNode("F2-FD");
        final I0160Message.ArtHierNodeText artHierNodeText3 = new I0160Message.ArtHierNodeText();
        artHierNodeText3.setLongText("Meat Fish & Deli");
        artHierNodeText3.setLangKeyIso("EN");
        artHierNode3.setArtHierNodeTexts(Arrays.asList(artHierNodeText3));

        final I0160Message.ArtHierNode artHierNode4 = new I0160Message.ArtHierNode();
        artHierNode4.setHierLevel("06");
        artHierNode4.setHierNode("F6-F16C");
        artHierNode4.setParentNode("F2-FD");
        final I0160Message.ArtHierNodeText artHierNodeText4 = new I0160Message.ArtHierNodeText();
        artHierNodeText4.setLongText("Meat Fish & Deli");
        artHierNodeText4.setLangKeyIso("EN");
        artHierNode4.setArtHierNodeTexts(Arrays.asList(artHierNodeText4));

        final List<I0160Message.ArtHierNode> artHierNodeList = new ArrayList<>(3);
        artHierNodeList.add(artHierNode1);
        artHierNodeList.add(artHierNode2);
        artHierNodeList.add(artHierNode3);
        artHierNodeList.add(artHierNode4);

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
}
