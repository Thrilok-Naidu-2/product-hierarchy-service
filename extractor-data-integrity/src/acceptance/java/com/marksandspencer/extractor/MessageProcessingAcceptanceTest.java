package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.ProductHierarchyTreeFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST = "sample-I0160-manifest.xml";

    public static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MD_INTERFACE_MISSING = "sample-I0160-manifest-mdinterface-missing.xml";

    public static final String FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0160-manifest-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_MANIFEST_INVALID_FRANCHISE_NAME = "sample-I0020-manifest-invalid-franchise.xml";

    private static final String FILE_NAME_LOCATION_MANIFEST = "sample-I0006-manifest.xml";

    private static final int TOP_LEVEL = 1;

    private static final int DEPTH = 7;

    private static final int BREADTH = 2;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener dataIntegrityExtractor;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    private List<ProductHierarchy> productHierarchyList = ProductHierarchyTreeFactory.buildProductHierarchyNodes(TOP_LEVEL, DEPTH, BREADTH);

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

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
    public void before() throws Exception {
        productHierarchyRepository.saveAll(productHierarchyList);
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
        productHierarchyRepository.deleteAll();
    }

    @Test
    //@Disabled
    public void shouldAddOneDataIntegrityResultsForProductFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(1);

        assertDataIntegrityResultData();
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForLocationFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_LOCATION_MANIFEST);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);

        assertNoRecordsProcessed();
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_MD_INTERFACE_MISSING);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_HIERARCHY_MANIFEST_DATE_RANGE_EXCEEDS_MAXIMUM);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_MANIFEST_INVALID_FRANCHISE_NAME);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }

    private void assertDataIntegrityResultData() {
        assertNotNull(dataIntegrityResults);

        assertEquals("0000001261199272", dataIntegrityResults.get(0).getiDocInSap());
        assertEquals("0000001261199271", dataIntegrityResults.get(0).getiDocInMongo());

        assertEquals("2018-06-29T11:40:58Z", dataIntegrityResults.get(0).getLastUpdatedSource().toString());

        assertTrue(dataIntegrityResults.get(0).getNodeCountByLevelInSap().size() == 8);
        assertTrue(dataIntegrityResults.get(0).getNodeCountByLevelInMongo().size() == 8);
        assertTrue(dataIntegrityResults.get(0).getAdditionalNodeCountByLevelInSap().size() == 8);
        assertTrue(dataIntegrityResults.get(0).getAdditionalNodeCountByLevelInMongo().size() == 8);
    }

    private void assertNoRecordsProcessed() {
        assertEquals(0, dataIntegrityResults.size());
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) throws InterruptedException {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        dataIntegrityExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        dataIntegrityExtractor.resetLatch();
    }

    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
    }
}
