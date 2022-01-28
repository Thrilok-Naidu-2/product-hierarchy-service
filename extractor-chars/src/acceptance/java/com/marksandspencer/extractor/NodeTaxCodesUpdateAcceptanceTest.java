package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extensions.KafkaContainerExtension;
import com.marksandspencer.extensions.MongoContainerExtension;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.configuration.DatabaseConfig;
import com.marksandspencer.extractor.configuration.KafkaConfig;
import com.marksandspencer.extractor.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.extractor.handler.NodeCharacteristicsDeletionHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.handler.event.KafkaEventProcessor;
import com.marksandspencer.extractor.handler.event.NodeTaxCodeEventMessageHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.utils.files.FileUtils;

import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.domain.LookUp;
import com.marksandspencer.utils.middleware.repository.LookupRepository;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import org.json.JSONArray;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;



import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.getJsonFromFile;


import static org.hamcrest.core.Is.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;



@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = {ApplicationConfig.class, KafkaConfig.class, DatabaseConfig.class, Listener.class, KafkaEventProcessor.class, NodeTaxCodeEventMessageHandler.class, DefaultTaxCodeService.class, LookupRepository.class, NodeCharacteristicsDeletionHandler.class, NodeCharacteristicsUpdateHandler.class})
@EnableMongoRepositories(basePackages = {"com.marksandspencer.utils.middleware.repository", "com.marksandspencer.extractor.repository"})
@EnableAutoConfiguration(exclude = EmbeddedMongoAutoConfiguration.class)
@DirtiesContext
public class NodeTaxCodesUpdateAcceptanceTest {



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


