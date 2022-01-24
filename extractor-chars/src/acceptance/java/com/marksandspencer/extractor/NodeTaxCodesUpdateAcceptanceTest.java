package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.domain.LookUp;
import com.marksandspencer.utils.middleware.repository.LookupRepository;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import org.json.JSONArray;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;
import static org.junit.jupiter.api.Assertions.assertEquals;


@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class NodeTaxCodesUpdateAcceptanceTest {

    @Autowired
    private Listener listener;

    @Autowired
    DefaultTaxCodeService defaultTaxCodeService;

    @Resource
    private LookupRepository lookupRepository;


    private static final String FILENAME_JSON_TAX_CODES = "defaultTaxCodes.json";

    private static final String DEFAULT_TAX_CODE_TABLE = "Default_Tax_Code";

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @BeforeEach
    public void setUp() throws Exception {
        buildDefaultTaxCodeLookupRecords();
    }

    @AfterEach
    public void tearDown() {
        LookUp lookUp = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);
        lookupRepository.delete(lookUp);

    }

    private void buildDefaultTaxCodeLookupRecords() throws IOException, JSONException {
        final JsonNode json = getJsonFromFile(FILENAME_JSON_TAX_CODES);
        ObjectMapper mapper = new ObjectMapper();
        List<DefaultTaxCode.DefaultTaxCodeRecord> taxCodeLoadedList = new ArrayList<DefaultTaxCode.DefaultTaxCodeRecord>();

        taxCodeLoadedList = mapper.readValue(new JSONArray(json.toString()).toString(), new TypeReference<List<DefaultTaxCode.DefaultTaxCodeRecord>>() {
        });

        defaultTaxCodeService.save(taxCodeLoadedList);
    }












}


