package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.configuration.TestMqConfig;
import com.marksandspencer.extractor.domain.persistence.LanguageDescription;
import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.DeptDescTranslationRecordFactory;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.MqMessageHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyDeletionHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.extractor.mq.MqPrimaryListener;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MqContainerExtension;
import com.marksandspencer.utils.middleware.domain.DeptDescTranslation;
import com.marksandspencer.utils.middleware.service.DeptDescTranslationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import javax.inject.Inject;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT,
        classes = {TestMqConfig.class, ApplicationConfig.class, MqPrimaryListener.class, MqListener.class, ProductHierarchyUpdateHandler.class, ProductHierarchyDeletionHandler.class, MqMessageHandler.class})
@EnableAutoConfiguration
@ActiveProfiles("test")
@EnableJms
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
//@Disabled
public class ProductHierarchyMqAcceptanceTest {

    @Autowired
    private MqListener listener;

    @Autowired
    private DeptDescTranslationService deptDescTranslationService;

    @Resource
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private JmsTemplate jmsTemplate;

    @Inject
    private TestMqConfig testConfig;

    private static final String productHierarchyCompleteMessage = ProductHierarchyFactory.getI0160Message_CompleteMessage();

    private static final String productHierarchyCompleteMessageWithoutAuditFields = ProductHierarchyFactory.getI0160Message_CompleteMessageWithoutAuditParams();

    private final String productHierarchyUpdateMessage = ProductHierarchyFactory.getI0160Message_updateMessage();

    private final String productHierarchyDeleteMessage = ProductHierarchyFactory.getI0160Message_deleteMessage();

    private final String productHierarchyChildAddedMessage = ProductHierarchyFactory.getI0160Message_newChildAdded();

    private final String productHierarchyOutOfSequenceMessage = ProductHierarchyFactory.getI0160Message_outOfSequenceMessage();

    public static final String LAST_UPDATED_SOURCE = "2016-12-07T17:41:36";

    public static final String MESSAGE_ID = "66426b1cbca411e68d9600001a66643e01";

    public static final String SOURCE_TRANSACTION_ID = "0000000636165327";

    public static final String NOT_DEFINED_MESSAGE_ID = "NotDefined";

    public static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00";

    public static final String NOT_DEFINED_SOURCE_TRANSACTION_ID = "NotDefined";

    public static final String HIERARCHY_LEVEL_8 = "08";

    @RegisterExtension
    public static final MqContainerExtension MQ_CONTAINER_EXTENSION = new MqContainerExtension();

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_EXTENSION = new MongoContainerExtension();

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("mq.host1", MQ_CONTAINER_EXTENSION.getHost());
        System.setProperty("mq.port", String.valueOf(MQ_CONTAINER_EXTENSION.getPort()));
        System.setProperty("mq.queue", MQ_CONTAINER_EXTENSION.getQueueName());
        System.setProperty("mq.channel", MQ_CONTAINER_EXTENSION.getQueueChannelName());
        System.setProperty("mq.queue-manager1", MQ_CONTAINER_EXTENSION.getQueueManagerName());
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_EXTENSION.getConnectionUrl());
    }

    @BeforeEach
    public void setup() throws InterruptedException {
        //TODO Introducing to mitigate the MQ Exception which occur randomly . Need to revisit Later
        Thread.sleep(10000);
        prepareDeptDescTranslationRepository();
    }

    @AfterEach
    public void tearDown() throws Exception {
        productHierarchyRepository.deleteAll();

    }

    private void prepareDeptDescTranslationRepository() {
        final List<DeptDescTranslation.DeptDescTranslationRecord> records = new ArrayList<DeptDescTranslation.DeptDescTranslationRecord>();
        records.add(DeptDescTranslationRecordFactory.buildDeptDescTranslationrecord());
        deptDescTranslationService.save(records);
    }

    @Test
    public void runTestsInSpecificOrder() throws Exception {
        insertNewHierarchies();

        deleteSevenOldHierarchyLevel8Children();

        updateExistingHierarchyParentChanged();
    }

    @Test
    public void shouldNotProcessMessageThatIsOlderThanTheProductHierarchyRecordInDb() throws Exception {
        insertNewHierarchies();

        sendOutOfSequenceMessageAndAssertNoUpdate();
    }

    @Test
    public void shouldSetHeaderAuditDataFromMessage() throws Exception {
        sendAndProcessCompleteMessage(productHierarchyCompleteMessage);
        assertHeaderAuditValues(MESSAGE_ID, LAST_UPDATED_SOURCE, SOURCE_TRANSACTION_ID);

    }

    @Test
    public void shouldSetHeaderAuditDataNotPresentInMessage() throws Exception {
        sendAndProcessCompleteMessage(productHierarchyCompleteMessageWithoutAuditFields);
        assertHeaderAuditValues(NOT_DEFINED_MESSAGE_ID, NOT_DEFINED_LAST_UPDATED_SOURCE, NOT_DEFINED_SOURCE_TRANSACTION_ID);

    }

    @Test
    public void shouldSetLastUpdatedAuditFieldWhenRecordCreated() throws Exception {
        Instant startTime = Instant.now();
        sendAndProcessCompleteMessage(productHierarchyCompleteMessage);
        Instant endTime = Instant.now();
        Instant lastUpdated = productHierarchyRepository.findById("F8-F011088").get().getLastUpdated();
        assertTimeBetween(lastUpdated, startTime, endTime);
    }

    public void insertNewHierarchies() throws Exception {
        assertEquals(0, productHierarchyRepository.count());

        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyCompleteMessage);

        waitForCompletion(5000, 6000);

        assertProductHierarchyNodeCount(41, 769, 604);

        //check parent for product that will be updated in later test
        ProductHierarchy productHierarchy = productHierarchyRepository.findById("F8-F011088").get();
        assertTrue(productHierarchy.getParents().contains(new NodeData("F7-F011103", "07", "Eggs", Arrays.asList(new LanguageDescription("Eggs", "EN")))));
    }


    public void deleteSevenOldHierarchyLevel8Children() throws Exception {
        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyDeleteMessage);

        waitForCompletion(5000, 6000);

        assertProductHierarchyNodeCount(34, 762, 598);

        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F018688"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F018725"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F018900"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F018048"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F013124"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F013147"));  // this one was in the upload from the first test file but is now deleted
        assertEquals(Optional.empty(), productHierarchyRepository.findById("F8-F014587"));  // this one was in the upload from the first test file but is now deleted

        ProductHierarchy updatedProductHierarchy = productHierarchyRepository.findById("F7-F01520").get();
        assertTrue(updatedProductHierarchy.isLeafNode()); // since all the level 8 children are deleted level 7 node becomes leaf node
    }

    public void addChildToNonLevel8LeafNode() throws Exception {
        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyChildAddedMessage);

        assertProductHierarchyNodeCount(39, 767, 601);

        waitForCompletion(5000, 6000);

        ProductHierarchy level7ProductHierarchy = productHierarchyRepository.findById("F7-F01520").get();
        assertFalse(level7ProductHierarchy.isLeafNode()); // since a new child node at level 8 is added to this level 7 node, it becomes a non leaf node

        ProductHierarchy level8ProductHierarchy = productHierarchyRepository.findById("F8-F013124").get();
        assertTrue(level8ProductHierarchy.isLeafNode()); // this level 8 node is the new leaf node
    }

    public void updateExistingHierarchyParentChanged() throws Exception {

        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyUpdateMessage);

        waitForCompletion(5000, 6000);

        // check that new parent has been updated
        ProductHierarchy updatedProductHierarchy = productHierarchyRepository.findById("F8-F011088").get();
        assertTrue(updatedProductHierarchy.getParents().contains(new NodeData("G7-T35319", "07", "Design Bedsets", Arrays.asList(new LanguageDescription("Design Bedsets", "EN")))));

        assertProductHierarchyNodeCount(1, 27, 13);
    }

    public void sendOutOfSequenceMessageAndAssertNoUpdate() throws Exception {
        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyOutOfSequenceMessage);

        waitForCompletion(5000, 6000);

        // In the out of sequence message one node's description altered and three nodes deleted,
        // we asset that this message is not processed by checking that the description is not altered and the three nodes still present.
        assertProductHierarchyNodeCount(41, 769, 604);

        ProductHierarchy updatedProductHierarchy = productHierarchyRepository.findById("F8-F018238").get();
        assertTrue(updatedProductHierarchy.getDescription().equals("Turkey Crowns"));
        assertTrue(updatedProductHierarchy.getParents().contains(new NodeData("F7-F011110", "07", "Xmas Turkeys", Arrays.asList(new LanguageDescription("Xmas Turkeys", "EN")))));

        ProductHierarchy productHierarchyNode1 = productHierarchyRepository.findById("F8-F018688").get();
        assertNotNull(productHierarchyNode1);
        ProductHierarchy productHierarchyNode2 = productHierarchyRepository.findById("F8-F018725").get();
        assertNotNull(productHierarchyNode2);
        ProductHierarchy productHierarchyNode3 = productHierarchyRepository.findById("F8-F018900").get();
        assertNotNull(productHierarchyNode3);
    }

    private void assertProductHierarchyNodeCount(int level8NodeCount, int totalNodeCount, int leafNodeCount) {
        assertEquals(totalNodeCount, productHierarchyRepository.count());
        assertEquals(leafNodeCount, productHierarchyRepository.countByLeafNodeTrue());
        assertEquals(level8NodeCount, productHierarchyRepository.countByLevel(HIERARCHY_LEVEL_8));
    }

    public void sendAndProcessCompleteMessage(String productHierarchyMessage) throws Exception {
        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), productHierarchyMessage);
        waitForCompletion(8000, 8000);
    }

    public void assertHeaderAuditValues(String messageId, String lastUpdatedSource, String sourceTrandactionId) {
        ProductHierarchy productHierarchy = productHierarchyRepository.findById("F8-F011088").get();
        assertEquals(productHierarchy.getMessageId(), messageId);
        assertEquals(productHierarchy.getLastUpdatedSource(), Instant.parse(lastUpdatedSource + "Z"));
        assertEquals(productHierarchy.getSourceTransactionId(), sourceTrandactionId);
        assertNotNull(productHierarchy.getLastUpdated());
    }

    private void assertTimeBetween(Instant time, Instant startTime, Instant endTime) {
        assertNotNull(time);
        assertFalse(time.isBefore(startTime));
        assertFalse(time.isAfter(endTime));
    }

    private void waitForCompletion(int sendMessageDelay, int receiveMessageDelay) throws InterruptedException {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(testConfig::hasReceivedMessages);
        Thread.sleep(receiveMessageDelay);  //additional wait for messages to be processed and database populated
    }
}

