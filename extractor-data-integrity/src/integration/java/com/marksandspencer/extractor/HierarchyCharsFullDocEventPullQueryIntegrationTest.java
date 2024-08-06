package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductHierDelete;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchyChars;
import com.marksandspencer.extractor.factory.ProductHierCharsFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyCharsDeleteRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyCharsRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.KsqlObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class HierarchyCharsFullDocEventPullQueryIntegrationTest {

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:60000}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Value("${ksqlDB.productHierarchyCharsFullDocumentEventStream}")
    private String productHierarchyCharsFullDocumentEventStream;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private ProductHierarchyCharsRepository productHierarchyCharsRepository;

    @Autowired
    private ProductHierarchyCharsDeleteRepository productHierarchyCharsDeleteRepository;

    @Autowired
    Client client;

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String FILE_NAME_PRODUCTHIER = "sample-I0882-eventrecon.xml";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public void setUpData() throws ExecutionException, InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put("hiernode", "F3-EX05").put("id", "1").put("type", "enterpriseservices.producthierarchy.all.replaced"),
                new KsqlObject().put("hiernode", "F3-EX06").put("id", "2").put("type", "enterpriseservices.producthierarchy.all.replaced"),
                new KsqlObject().put("subject", "/api/producthierarchy/v1/id/F5-F03").put("id", "3")
                        .put("type", "enterpriseservices.producthierarchy.all.deleted"));

        insert(rows, productHierarchyCharsFullDocumentEventStream).join();
        Thread.sleep(5000);
    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
        List<ProductHierarchyChars> hierChars = ProductHierCharsFactory.buildHierChars();
        productHierarchyCharsRepository.saveAll(hierChars);
        ProductHierDelete hierCharsDelete = ProductHierCharsFactory.buildHierCharsDelete();
        productHierarchyCharsDeleteRepository.save(hierCharsDelete);
    }

    @Test
    public void shouldAddOneDataIntegrityResultsForMissingProductHierarchyCharsEvent() throws Exception {

        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(FILE_NAME_PRODUCTHIER);
        Thread.sleep(20000);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals("F3-EX07", dataIntegrityResults.get(0).getMissingProductHierarchyCharsEventsByHierNode().get(0));
        assertEquals(1, dataIntegrityResults.get(0).getMissingProductHierarchyCharsDeleteEventsByHierNode().size());
    }

    private void addManifestMessageToKafkaFromFile(final String fileName) throws InterruptedException {

        String fileContents = FileUtils.readFile(fileName);
        Instant currenttime = Instant.now();
        Instant startTime = currenttime.minus(2, ChronoUnit.MINUTES);
        Instant endTime = currenttime.plus(2, ChronoUnit.MINUTES);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.ofOffset("UTC", ZoneOffset.UTC));
        fileContents = fileContents.replaceFirst("<STATIM>24.01.2023 07:10:00</STATIM>", "<STATIM>" + formatter.format(startTime) + "</STATIM>");
        fileContents = fileContents.replaceFirst("<ENDTIM>24.01.2023 07:15:00</ENDTIM>", "<ENDTIM>" + formatter.format(endTime) + "</ENDTIM>");
        Thread.sleep(2000);
        template.send(topic, fileContents);
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private CompletableFuture<Void> insert(Collection<KsqlObject> rows, String streamName) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto(streamName, row))
                        .toArray(CompletableFuture[]::new)
        );
    }

    @AfterEach
    public void cleanUp() {
        dataIntegrityRepository.deleteAll();
        productHierarchyCharsRepository.deleteAll();
        productHierarchyCharsDeleteRepository.deleteAll();

    }
}
