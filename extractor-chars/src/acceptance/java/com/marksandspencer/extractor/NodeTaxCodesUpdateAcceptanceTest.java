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
import org.junit.jupiter.api.Test;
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
import java.util.concurrent.TimeUnit;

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
    private Listener listener;

    @Autowired
    DefaultTaxCodeService defaultTaxCodeService;

    @Resource
    private LookupRepository lookupRepository;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static final String FILENAME_JSON_TAX_CODES = "defaultTaxCodes.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_EXIST_IN_DB = "i0160_node_tax_code_event_message_in_db.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_NOT_EXIST_IN_DB = "i0160_node_tax_code_event_message_not_in_db.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_EXIST_PARTIAL_IN_DB = "i0160_node_tax_code_event_message_partial_in_db.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_INVALID = "i0160_node_tax_code_event_message_invalid.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_GREATER = "i0160_node_tax_code_greater_timestamp.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_SMALLER = "i0160_node_tax_code_smaller_timestamp.json";

    private static final String NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_NOT_IN_DB = "i0160_node_tax_code_no_timestamp_in_db.json";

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

    @Test
    public void shouldUpdateTaxCodesAsExpectedPresentInDb() throws InterruptedException, IOException {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = getTaxCodesToBeUpdated(NODE_TAX_CODE_EVENT_MESSAGE_EXIST_IN_DB);
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_EXIST_IN_DB);
        assertTaxCodesUpdatedAsExpected(nodeTaxCodeUpdateEvent, 99);

    }

    @Test
    public void shouldUpdateTaxCodesAsExpectedNotPresentInDb() throws InterruptedException, IOException {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = getTaxCodesToBeUpdated(NODE_TAX_CODE_EVENT_MESSAGE_NOT_EXIST_IN_DB);
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_NOT_EXIST_IN_DB);
        assertTaxCodesUpdatedAsExpected(nodeTaxCodeUpdateEvent, 103);

    }

    @Test
    public void shouldUpdateTaxCodesAsExpectedPresentPartialInDb() throws InterruptedException, IOException {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = getTaxCodesToBeUpdated(NODE_TAX_CODE_EVENT_MESSAGE_EXIST_PARTIAL_IN_DB);
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_EXIST_PARTIAL_IN_DB);
        assertTaxCodesUpdatedAsExpected(nodeTaxCodeUpdateEvent, 101);

    }

    @Test
    public void shouldNotUpdateTaxCodesForInvalidMessage() throws InterruptedException, IOException {
        LookUp lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDbBeforeCall = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_INVALID);
        lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDbAfterCall = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();
        assertEquals(defaultTaxCodeRecordsFromDbBeforeCall, defaultTaxCodeRecordsFromDbAfterCall);

    }

    @Test
    public void shouldUpdateTaxCodeForGreaterTimeStamp() throws InterruptedException, IOException {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = getTaxCodesToBeUpdated(NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_GREATER);
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_GREATER);
        assertTaxCodesUpdatedAsExpected(nodeTaxCodeUpdateEvent, 99);
    }

    @Test
    public void shouldNotUpdateTaxCodesForSmallerTimeStamp() throws InterruptedException, IOException {
        LookUp lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDbBeforeCall = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_SMALLER);
        lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDbAfterCall = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();
        assertEquals(defaultTaxCodeRecordsFromDbBeforeCall, defaultTaxCodeRecordsFromDbAfterCall);
    }

    @Test
    public void shouldUpdateForNullTimeStamp() throws InterruptedException, IOException {
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = getTaxCodesToBeUpdated(NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_NOT_IN_DB);
        putFileOnKafka(NODE_TAX_CODE_EVENT_MESSAGE_TIMESTAMP_NOT_IN_DB);
        assertTaxCodesUpdatedAsExpected(nodeTaxCodeUpdateEvent, 99);
    }


    private NodeTaxCodeUpdateEvent getTaxCodesToBeUpdated(String fileName) throws IOException {
        JsonNode jsonNode = FileUtils.getJsonFromFile(fileName);
        String eventMessage = jsonNode.toString();
        ObjectMapper objectMapper = new ObjectMapper();
        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = (NodeTaxCodeUpdateEvent) objectMapper.readValue(eventMessage, NodeTaxCodeUpdateEvent.class);

        return nodeTaxCodeUpdateEvent;

    }

    private void putFileOnKafka(final String fileName) throws InterruptedException {
        final String message = FileUtils.readFile(fileName);
        putMessageOnKafka(message);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private void assertTaxCodesUpdatedAsExpected(NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent, int size) {

        LookUp lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();

        assertThat(defaultTaxCodeRecordsFromDb.size(), is(size));
        List<NodeTaxCodeUpdateEvent.EventMessage> eventMessages = nodeTaxCodeUpdateEvent.getEventMessages();
        for (NodeTaxCodeUpdateEvent.EventMessage eventMessage : eventMessages) {
            assertEquals(eventMessage.getTaxCode(), defaultTaxCodeService.getTaxCodeByNodeId(eventMessage.getNodeId()));
        }

    }
}


