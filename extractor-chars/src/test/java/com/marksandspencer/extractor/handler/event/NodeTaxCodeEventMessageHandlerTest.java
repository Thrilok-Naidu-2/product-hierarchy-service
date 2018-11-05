package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.exception.EventMessageHandlerException;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.domain.LookUp;
import com.marksandspencer.utils.middleware.domain.LookupTableObject;
import com.marksandspencer.utils.middleware.repository.LookupRepository;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import org.json.JSONArray;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import util.EventUtils;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;
import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.hamcrest.core.Is.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NodeTaxCodeEventMessageHandlerTest {

    @Mock
    private DefaultTaxCodeService defaultTaxCodeService;

    @Mock
    LookupRepository lookupRepository;

    @InjectMocks
    NodeTaxCodeEventMessageHandler nodeTaxCodeEventMessageHandler;

    private static final String DEFAULT_TAX_CODE_TABLE = "Default_Tax_Code";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE = "i0160_node_tax_code_event_message.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_EMPTY = "i0160_node_tax_code_event_message_empty.json";

    private static final String NODE_TAX_CODE_JSON = "NodeTaxCodes.json";

    private static final String NODE_TAX_CODE_JSON_UPDATED = "NodeTaxCodes_Updated.json";

    private static final String NODE_TAX_CODE_WITH_TIMESTAMP_DB = "NodeTaxCodesWithTimeStamp_DB.json";

    private static final String NODE_TAX_CODE_WITH_TIMESTAMP_UPDATED = "NodeTaxCodesToUpdateWithTimeStamp.json";

    private static final String NODE_TAX_CODE_WITH_SMALLER_TIMESTAMP = "NodeTaxCodesToUpdateWithSmallerTimeStamp.json";

    private static final String NODE_TAX_CODE_WITH_NO_TIMESTAMP = "NodeTaxCodesWithOutTimeStamp_DB.json";

    private static final String NODE_TAX_CODE_WITHOUT_TIMESTAMP_IN_DB = "NodeTaxCodesToUpdateWithTimeStampForDbWithOutTimeStamp.json";

    private static  final String NODE_TAX_CODE_WITH_GREATER_TIMESTAMP_IN_DB ="NodeTaxCodeWithGreaterTimeStamp_DB.json";
    @Test
    public void shouldProcessInputDefaultTaxCodes() throws Exception {
        when(lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE)).thenReturn(buildDefaultTaxCodeRecords());
        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE);
        nodeTaxCodeEventMessageHandler.processMessage(eventMessage);
        verify(defaultTaxCodeService, times(1)).save(any());

    }

    @Test
    public void shouldNotProcessInputDefaultTaxCodesIfEventMessagesAreEmpty() throws Exception {
        when(lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE)).thenReturn(buildDefaultTaxCodeRecords());
        String eventMessage = EventUtils.buildEventMessage(NODE_TAX_CODE_EVENT_MESSAGE_EMPTY);
        try {
            nodeTaxCodeEventMessageHandler.processMessage(eventMessage);
            fail("Expected an exception to be thrown as event messages are empty");
        } catch (EventMessageHandlerException e) {
            assertEquals("Node Tax code Update Event Messages are Empty. Unable to process further", e.getMessage());
        }
    }

    @Test
    public void shouldFilterNodeTaxCodesForUpdateIfRecordsAvailableInDb() throws Exception {
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsInDb =  getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_JSON);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate =  getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_JSON_UPDATED);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsUpdated = nodeTaxCodeEventMessageHandler.buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsInDb, defaultTaxCodeRecordsToUpdate);

        assertThat(defaultTaxCodeRecordsUpdated.size(), is(4));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getNodeId(), is("Node1"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTaxCode(), is("1a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getNodeId(), is("Node2"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getTaxCode(), is("2a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(2).getNodeId(), is("Node3"));
        assertThat(defaultTaxCodeRecordsUpdated.get(2).getTaxCode(), is("3a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(3).getNodeId(), is("Node4"));
        assertThat(defaultTaxCodeRecordsUpdated.get(3).getTaxCode(), is("4"));
    }

    @Test
    public void shouldFilterNodeTaxCodesForUpdateIfRecordsAvailableInDbAndTimeStampIsGreater() throws Exception {
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsInDb = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITH_TIMESTAMP_DB);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITH_TIMESTAMP_UPDATED);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsUpdated = nodeTaxCodeEventMessageHandler.buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsInDb, defaultTaxCodeRecordsToUpdate);
        assertThat(defaultTaxCodeRecordsUpdated.size(), is(1));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getNodeId(), is("Node5"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTaxCode(), is("6"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTimeStamp().toString(), is("2018-10-30T05:48:49.491Z"));
    }

    @Test
    public void shouldFilterNodeTaxCodesForUpdateIfRecordsAvailableInDbAndTimeStampIsNull() throws Exception {
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsInDb = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITH_NO_TIMESTAMP);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITHOUT_TIMESTAMP_IN_DB);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsUpdated = nodeTaxCodeEventMessageHandler.buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsInDb, defaultTaxCodeRecordsToUpdate);
        assertThat(defaultTaxCodeRecordsUpdated.size(), is(1));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getNodeId(), is("Node5"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTaxCode(), is("6"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTimeStamp().toString(), is("2018-05-30T05:48:49.491Z"));

    }

    @Test
    public void shouldNotProcessInputIfEventTimeStampIsSmall() throws Exception {

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsInDb = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITH_GREATER_TIMESTAMP_IN_DB);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate = getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_WITH_SMALLER_TIMESTAMP);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsUpdated = nodeTaxCodeEventMessageHandler.buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsInDb, defaultTaxCodeRecordsToUpdate);
        assertThat(defaultTaxCodeRecordsUpdated.size(), is(2));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getNodeId(), is("Node1"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTaxCode(), is("5"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTimeStamp().toString(), is("2018-05-30T05:48:49.491Z"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getNodeId(), is("Node3"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getTaxCode(), is("5"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getTimeStamp().toString(), is("2018-04-30T05:48:49.491Z"));
    }


    @Test
    public void shouldFilterNodeTaxCodesForUpdateIfDbRecordsAreEmpty() throws Exception {
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsInDb =  emptyList();
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate =  getDefaultTaxCodesFromJsonFile(NODE_TAX_CODE_JSON_UPDATED);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsUpdated = nodeTaxCodeEventMessageHandler.buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsInDb, defaultTaxCodeRecordsToUpdate);

        assertThat(defaultTaxCodeRecordsUpdated.size(), is(4));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getNodeId(), is("Node1"));
        assertThat(defaultTaxCodeRecordsUpdated.get(0).getTaxCode(), is("1a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getNodeId(), is("Node2"));
        assertThat(defaultTaxCodeRecordsUpdated.get(1).getTaxCode(), is("2a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(2).getNodeId(), is("Node3"));
        assertThat(defaultTaxCodeRecordsUpdated.get(2).getTaxCode(), is("3a"));
        assertThat(defaultTaxCodeRecordsUpdated.get(3).getNodeId(), is("Node4"));
        assertThat(defaultTaxCodeRecordsUpdated.get(3).getTaxCode(), is("4"));
    }


    private List<DefaultTaxCode.DefaultTaxCodeRecord> getDefaultTaxCodesFromJsonFile(String fileName) throws Exception {
        final JsonNode json = getJsonFromFile(fileName);
        ObjectMapper mapper = new ObjectMapper();
        List<DefaultTaxCode.DefaultTaxCodeRecord> taxCodeLoadedList = new ArrayList<DefaultTaxCode.DefaultTaxCodeRecord>();

        taxCodeLoadedList = mapper.readValue(new JSONArray(json.toString()).toString(), new TypeReference<List<DefaultTaxCode.DefaultTaxCodeRecord>>() {
            });
        return taxCodeLoadedList;

    }

    private LookUp buildDefaultTaxCodeRecords() {

        DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCode1 = new DefaultTaxCode.DefaultTaxCodeRecord();
        defaultTaxCode1.setNodeId("Node1");
        defaultTaxCode1.setTaxCode("1");
        defaultTaxCode1.setTimeStamp(Instant.now());
        DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCode2 = new DefaultTaxCode.DefaultTaxCodeRecord();
        defaultTaxCode2.setNodeId("Node2");
        defaultTaxCode2.setTaxCode("2");
        DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCode3 = new DefaultTaxCode.DefaultTaxCodeRecord();
        defaultTaxCode3.setNodeId("Node3");
        defaultTaxCode3.setTaxCode("3");

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecords = asList(defaultTaxCode1, defaultTaxCode2, defaultTaxCode3);

        LookUp taxCodeLookup = new LookUp();
        taxCodeLookup.setTableId(DEFAULT_TAX_CODE_TABLE);
        LookupTableObject lookupObject = new LookupTableObject();
        lookupObject.setRecords(defaultTaxCodeRecords);
        taxCodeLookup.setLookup(lookupObject);

        return taxCodeLookup;
    }

}
