package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.event.ProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductHierarchyCharacteristicsEvent;
import com.marksandspencer.extractor.factory.ProductHierarchyCharacteristicsEventFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class CharacteristicsMessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "raw-characteristics-event-sample.json";

    private static final String ID = "8263240614000000012B022C0100296E5A100466396FD89C6A4E46B869C9C39CCB3293463C5F6964003C46322D4644000004";

    private static final String EXPECTED_PRODUCT_HIERARCHY_ID = "F5-F011";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "producthierarchy-chars-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "producthierarchy-event-invalid-sample.json";


    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    private static final String DELETE_INPUT_SAMPLE = "producthierarchy-deleted-raw-event.json";

    private static final String EXPECTED_PRODUCT_HIERARCHY_EVENT_TYPE = "enterpriseservices.producthierarchychars.all.deleted";

    private static final String ID_1 = "826329BC90000000012B022C0100296E5A100466396FD89C6A4E46B869C9C39CCB3293463C5F6964003C46332D45583035000004";

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout:10000}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String productHierarchyOutputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener productHierarchyListener;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final List<RawProductHierarchyCharacteristicsEvent> messages = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendProductHierarchyCharacteristicsEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productHierarchyOutputEventTopic));

        final String productHierarchyInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
        putMessageOnKafka(topic, productHierarchyInputEvent);
        productHierarchyListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

        final int giveUp = 1;
        int noRecordsCount = 0;
        int pollTryCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedProductHierarchyCharcteristicsEvent = consumer.poll(Duration.ofMillis(1000));
            if (receivedProductHierarchyCharcteristicsEvent.count() == 0) {
                pollTryCount++;
                if (pollTryCount > 5) {
                    System.out.println("Failing the testcase as there are no records polled from consumer");
                    assertEquals(false, receivedProductHierarchyCharcteristicsEvent.isEmpty());
                    break;
                } else {
                    continue;
                }
            }
            if (receivedProductHierarchyCharcteristicsEvent.count() > 0) {
                assertEquals(receivedProductHierarchyCharcteristicsEvent.isEmpty(), false);
                pollKafkaTopicAndAssertEventData(receivedProductHierarchyCharcteristicsEvent);
                consumer.commitAsync();
                break;
            }
        }

        consumer.close();
        Thread.sleep(5000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedProductHierarchyEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedProductHierarchyEvent.records(new TopicPartition(productHierarchyOutputEventTopic, 0)).get(0), "Product Hierarchy Event not sent");
        ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent = new ObjectMapper().readValue(receivedProductHierarchyEvent.records(new TopicPartition(productHierarchyOutputEventTopic, 0)).get(0).value(), ProductHierarchyCharacteristicsEvent.class);
        assertEventData(productHierarchyCharacteristicsEvent);

    }


    private void assertEventData(ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent) {
        testOutputEventSchema(productHierarchyCharacteristicsEvent);
        assertEquals(ID, productHierarchyCharacteristicsEvent.getId());
        assertNotNull(productHierarchyCharacteristicsEvent.getData());
        assertEquals(EXPECTED_PRODUCT_HIERARCHY_ID, productHierarchyCharacteristicsEvent.getData().getId());
    }


    private void testOutputEventSchema(ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(productHierarchyCharacteristicsEvent);

        ProductHierarchyCharacteristicsEvent expectedProductHierarchyEventFactory = ProductHierarchyCharacteristicsEventFactory.buildProductCharacteristicsEvent();
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedProductHierarchyEventFactory);
        assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));

    }

    @Test
    public void testCompareCharacteristicsInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));

    }

    @Test
    public void shouldSendDeleteProductHierarchyCharacteristicsEvent() throws Exception {

        Consumer<String, String> consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
        consumer.subscribe(Collections.singletonList(productHierarchyOutputEventTopic));

        final String supplierDeleteEvent = FileUtils.readFile(DELETE_INPUT_SAMPLE);
        putMessageOnKafka(topic, supplierDeleteEvent);
        productHierarchyListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);

        final int giveUp = 1;
        int noRecordsCount = 0;
        while (true) {
            final ConsumerRecords<String, String> receivedSupplierEvent = consumer.poll(Duration.ofMillis(1000));
            if (receivedSupplierEvent.count() == 0) {
                noRecordsCount++;
                if (noRecordsCount > giveUp) {
                    break;
                } else {
                    continue;
                }
            }
            assertEquals(receivedSupplierEvent.isEmpty(), false);
            pollKafkaTopicAndAssertEventDataOnDelete(receivedSupplierEvent);
            consumer.commitAsync();
        }

        consumer.close();
    }

    private void pollKafkaTopicAndAssertEventDataOnDelete(ConsumerRecords<String, String> receivedProductHierarchyCharacteristicsEvent) throws JsonProcessingException {
        assertNotNull(receivedProductHierarchyCharacteristicsEvent.records(new TopicPartition(productHierarchyOutputEventTopic, 0)).get(0), "Product Hierarchy Event not sent");
        ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent = new ObjectMapper().readValue(receivedProductHierarchyCharacteristicsEvent.records(new TopicPartition(productHierarchyOutputEventTopic, 0)).get(0).value(), ProductHierarchyCharacteristicsEvent.class);
        assertDeletedEventData(productHierarchyCharacteristicsEvent);
    }

    private void assertDeletedEventData(ProductHierarchyCharacteristicsEvent productHierarchyCharacteristicsEvent) {
        testOutputEventSchema(productHierarchyCharacteristicsEvent);
        assertEquals(ID_1, productHierarchyCharacteristicsEvent.getId());
        assertNull(productHierarchyCharacteristicsEvent.getData());
        assertEquals(EXPECTED_PRODUCT_HIERARCHY_EVENT_TYPE, productHierarchyCharacteristicsEvent.getType());
        assertEquals(EXPECTED_PRODUCT_HIERARCHY_EVENT_TYPE, productHierarchyCharacteristicsEvent.getType());
    }
}
