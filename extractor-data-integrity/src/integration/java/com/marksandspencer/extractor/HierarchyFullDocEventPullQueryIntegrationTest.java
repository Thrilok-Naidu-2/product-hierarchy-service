package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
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
public class HierarchyFullDocEventPullQueryIntegrationTest {

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout:60000}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    Client client;

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String FILE_NAME_PRODUCTHIER = "sample-I0882-eventrecon.xml";

    private static final String FILE_NAME_MISSING_PRODUCTHIER = "sample-I0882-eventrecon-missing-events.xml";

    private static final String STRING = "String";

    private static final String baseUrl = "/api/producthierarchy/v1/id/";

    private static final String enterpriseUrlReplaced = "enterpriseservices.producthierarchy.all.replaced";

    private static final String enterpriseUrlInserted = "enterpriseservices.producthierarchy.all.inserted";

    private static final String LEVEL = "level";

    private static final String type = "TYPE";

    private static final String id = "ID";

    private static final String enterpriseUrlDeleted = "enterpriseservices.producthierarchy.all.deleted";

    private static final String SUBJECT = "subject";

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
                new KsqlObject().put(STRING, baseUrl).put(id, "1")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "03"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX06").put(id, "2")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "03"),
                new KsqlObject().put(STRING, baseUrl  + "F3-EX07").put(id, "3")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "04"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX08").put(id, "4")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "04"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX09").put(id, "5")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "05"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX10").put(id, "6")
                        .put(type, enterpriseUrlReplaced).put(LEVEL, "05"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX11").put(id, "7")
                        .put(type, enterpriseUrlInserted).put(LEVEL, "06"),
                new KsqlObject().put(STRING, baseUrl + "F3-EX12").put(id, "8")
                        .put(type, enterpriseUrlInserted).put(LEVEL, "07"),
                new KsqlObject().put(SUBJECT, baseUrl + "F3-EX13").put(id, "9")
                        .put(type, enterpriseUrlDeleted).put(LEVEL, "07"));

        insert(rows).join();
        Thread.sleep(5000);

    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
    }

    @AfterEach
    public void cleanUp() {
        dataIntegrityRepository.deleteAll();
    }


    @Test
    public void shouldAddOneDataIntegrityResultsForProductHierarchyFromKafkaMessageAndKsqlStream() throws Exception {

        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(FILE_NAME_PRODUCTHIER);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(1, dataIntegrityResults.size());

    }

    @Test
    public void shouldAddOneDataIntegrityResultsForMissingProductHierarchyEvent() throws Exception {

        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(FILE_NAME_MISSING_PRODUCTHIER);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals("07", dataIntegrityResults.get(0).getMissingProductHierarchyEventsCountByLevel().get(4).getNodeLevel());
        assertEquals(1, dataIntegrityResults.get(0).getMissingProductHierarchyEventsCountByLevel().get(4).getNodeCount());
        assertEquals("F3-EX13", dataIntegrityResults.get(0).getDeletedProductHierarchyEventSent().get(0));
    }

    private void addManifestMessageToKafkaFromFile(final String fileName) throws InterruptedException {

        String fileContents = FileUtils.readFile(fileName);
        Instant currenttime = Instant.now();
        Instant startTime = currenttime.minus(2, ChronoUnit.MINUTES);
        Instant endTime = currenttime.plus(2, ChronoUnit.MINUTES);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.ofOffset("UTC", ZoneOffset.UTC));
        fileContents = fileContents.replaceFirst("<STATIM>12.07.2022 00:00:14</STATIM>", "<STATIM>" + formatter.format(startTime) + "</STATIM>");
        fileContents = fileContents.replaceFirst("<ENDTIM>12.07.2022 14:00:13</ENDTIM>", "<ENDTIM>" + formatter.format(endTime) + "</ENDTIM>");
        Thread.sleep(2000);
        template.send(topic, fileContents);
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private CompletableFuture<Void> insert(Collection<KsqlObject> rows) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("PRODUCTHIERARCHY_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new)
        );
    }

}
