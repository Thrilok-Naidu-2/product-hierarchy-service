package com.marksandspencer.extractor.handler.event;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.domain.LookUp;
import com.marksandspencer.utils.middleware.domain.LookupTableObject;
import com.marksandspencer.utils.middleware.repository.LookupRepository;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import org.json.JSONArray;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;
import static java.util.Arrays.asList;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class NodeTaxCodeEventMessageHandlerTest {

    @Mock
    private DefaultTaxCodeService defaultTaxCodeService;

    @Mock
    LookupRepository lookupRepository;

    private static final String DEFAULT_TAX_CODE_TABLE = "Default_Tax_Code";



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
