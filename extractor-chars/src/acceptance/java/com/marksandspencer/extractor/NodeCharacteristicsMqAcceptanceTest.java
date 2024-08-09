package com.marksandspencer.extractor;



import com.marksandspencer.extractor.config.TestMqConfig;
import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.factory.DefaultTaxCodeRecordFactory;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.NodeCharacteristicsDeletionHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.extractor.mq.MqPrimaryListener;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MqContainerExtension;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;

import static com.marksandspencer.extractor.factory.ProductHierarchyFactory.getI0160Message_withTaxCodeNode;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = {TestMqConfig.class, ApplicationConfig.class, MqListener.class, MqPrimaryListener.class, NodeCharacteristicsDeletionHandler.class, NodeCharacteristicsUpdateHandler.class})
@EnableAutoConfiguration
@EnableJms
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class NodeCharacteristicsMqAcceptanceTest {

    @Resource
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    @Autowired
    private JmsTemplate jmsTemplate;


    @Autowired
    private MqListener listener;

    @Inject
    private TestMqConfig testConfig;

    @Autowired
    private DefaultTaxCodeService defaultTaxCodeService;

    private static final String nodeCharacteristicsCompleteMessage = ProductHierarchyFactory.getI0160Message_CompleteMessage();

    private static final String nodeCharacteristicsCompleteMessageWithoutAuditFields = ProductHierarchyFactory.getI0160Message_CompleteMessageWithoutAuditParams();

    private final String nodeCharacteristicsUpdateMessage = ProductHierarchyFactory.getI0160Message_updateMessage();

    private final String nodeCharacteristicsDeleteMessage = ProductHierarchyFactory.getI0160Message_deleteMessage();

    private final String nodeCharacteristicsCharacteristicsDeletedMessage = ProductHierarchyFactory.getI0160Message_characteristicsDeletedMessage();

    private NodeCharacteristics nodeCharacteristics;

    private static final String NODE_CHARACTERISTICS_ID = "F5-F05";

    private static final String NODE_CHARACTERISTICS_ZERO_ATTRIBUTES_ID = "F3-EX07";

    private static final String NODE_CHARACTERISTICS_GIFT_RECEIPT_TRUE = "F5-F02";

    private static final String NODE_CHARACTERISTICS_GIFT_RECEIPT_FALSE = "F4-MM26";

    private static final String NODE_CHARACTERISTICS_WASTE_DISCOUNT_ID = "F5-F03";

    private static final String NODE_CHARACTERISTICS_NO_WASTE_DISCOUNT_ID = "F6-F03C";

    private static final String NODE_CHARACTERISTICS_WASTE_DISCOUNT_ID_LESS_THAN_THREE_CHARS = "F7-131284";

    private static final String NODE_CHARACTERISTICS_WASTE_DISCOUNT_PERC = "75";

    private static final String NODE_CHARACTERISTICS_REPORTING_SEQUENCE_NUMBER = "YN";

    private static final NodeAttribute NODE_ATTRIBUTE_1 = new NodeAttribute("GEN02", "X", null);

    private static final NodeAttribute NODE_ATTRIBUTE_1_UPDATED = new NodeAttribute("GEN02", "Y", "TEST");

    private static final NodeAttribute NODE_ATTRIBUTE_2 = new NodeAttribute("FRD01", null, "YNB2Y  O");

    private static final NodeAttribute NODE_ATTRIBUTE_2_UPDATED = new NodeAttribute("FRD01", null, "YNB2Y");

    private static final int TOTAL_NODE_CHARACTERISTICS = 124;

    public static final String LAST_UPDATED_SOURCE = "2016-12-07T17:41:36";

    public static final String MESSAGE_ID = "66426b1cbca411e68d9600001a66643e01";

    public static final String SOURCE_TRANSACTION_ID = "0000000636165327";

    public static final String NOT_DEFINED_MESSAGE_ID = "NotDefined";

    public static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00";

    public static final String NOT_DEFINED_SOURCE_TRANSACTION_ID = "NotDefined";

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
        assertRepositoryHasSize(0);
        prepareTaxCodeRepository();

    }

    private void prepareTaxCodeRepository() {
        final List<DefaultTaxCode.DefaultTaxCodeRecord> records = new ArrayList<DefaultTaxCode.DefaultTaxCodeRecord>();
        records.add(DefaultTaxCodeRecordFactory.buildTaxCoderecord());
        defaultTaxCodeService.save(records);
    }

    @AfterEach
    public void tearDown() throws Exception {
        nodeCharacteristicsRepository.deleteAll(nodeCharacteristicsRepository.findAll());
    }

    @Test
    public void shouldInsertCharacteristics() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);

        assertRepositoryHasSize(TOTAL_NODE_CHARACTERISTICS);

        findNodeCharacteristics(NODE_CHARACTERISTICS_ID);

        assertNodeHasNumberOfCharacteristics(2);

        assertNodeContainsAttribute(NODE_ATTRIBUTE_1);

        assertNodeContainsAttribute(NODE_ATTRIBUTE_2);
    }

    @Test
     public void shouldHaveNoAttributes() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);

        findNodeCharacteristics(NODE_CHARACTERISTICS_ZERO_ATTRIBUTES_ID);

        assertNodeHasNoCharacteristics();
    }

    @Test
    public void shouldDeleteAttribute() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);

        processFile(nodeCharacteristicsDeleteMessage);

        assertRepositoryHasSize(TOTAL_NODE_CHARACTERISTICS);

        findNodeCharacteristics(NODE_CHARACTERISTICS_ID);

        assertNodeHasNumberOfCharacteristics(1);

        assertNodeContainsAttribute(NODE_ATTRIBUTE_2_UPDATED);
    }

    @Test
    public void shouldUpdateAttribute() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);

        processFile(nodeCharacteristicsUpdateMessage);

        assertRepositoryHasSize(TOTAL_NODE_CHARACTERISTICS);

        findNodeCharacteristics(NODE_CHARACTERISTICS_ID);

        assertNodeHasNumberOfCharacteristics(2);

        assertNodeContainsAttribute(NODE_ATTRIBUTE_1_UPDATED);

        assertNodeContainsAttribute(NODE_ATTRIBUTE_2_UPDATED);
    }

    @Test
    public void shouldDeleteCharacteristics() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        processFile(nodeCharacteristicsCharacteristicsDeletedMessage);

        assertRepositoryHasSize(TOTAL_NODE_CHARACTERISTICS - 1);

        assertNodeCharacteristicsDoesNotExist(NODE_CHARACTERISTICS_ID);
    }

    @Test
    public void testNodeCharacteristicsWithOutAttributes() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_ZERO_ATTRIBUTES_ID);
        assertNodeCharacteristicsValuesWithOutAttributes();
    }

    @Test
    public void testNodeGiftReceipt_ValidValues() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_GIFT_RECEIPT_TRUE);
        assertNodeCharacteristicsGiftReceiptForTrue();
    }

    @Test
    public void testNodeGiftReceipt_InValidValues() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_GIFT_RECEIPT_FALSE);
        assertNodeCharacteristicsGiftReceiptForFalse();
    }

    @Test
    public void shouldNotHaveWasteDiscountPerc() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_NO_WASTE_DISCOUNT_ID);
        assertNodeCharactesristicsNotContainWasteDiscount();
    }

    @Test
    public void shouldHaveWasteDiscountPerc() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_WASTE_DISCOUNT_ID);
        assertNodeCharactesristicsContainsWasteDiscount();
    }

    @Test
    public void shouldHaveReportingSequenceNumber() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_ID);
        assertNodeCharacteristicsContainsReportingSequenceNumber();
    }

    @Test
    public void shouldHandleWasteDiscointPercLessThanThreeChars() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        findNodeCharacteristics(NODE_CHARACTERISTICS_WASTE_DISCOUNT_ID_LESS_THAN_THREE_CHARS);
        assertNodeCharactesristicsNotContainWasteDiscount();
    }

    @Test
    public void shouldSetHeaderAuditDataFromMessage() throws Exception {
        processFile(nodeCharacteristicsCompleteMessage);
        assertHeaderAuditValues(MESSAGE_ID, LAST_UPDATED_SOURCE, SOURCE_TRANSACTION_ID);

    }

    @Test
    public void shouldSetHeaderAuditDataNotPresentInMessage() throws Exception {
        processFile(nodeCharacteristicsCompleteMessageWithoutAuditFields);
        assertHeaderAuditValues(NOT_DEFINED_MESSAGE_ID, NOT_DEFINED_LAST_UPDATED_SOURCE, NOT_DEFINED_SOURCE_TRANSACTION_ID);

    }

    @Test
    public void shouldSetLastUpdatedAuditFieldWhenRecordCreated() throws Exception {
        Instant startTime = Instant.now();
        processFile(nodeCharacteristicsCompleteMessage);
        Instant endTime = Instant.now();
        Instant lastUpdated = nodeCharacteristicsRepository.findById(NODE_CHARACTERISTICS_ID).orElseGet(null).getLastUpdated();
        assertTimeBetween(lastUpdated, startTime, endTime);
    }

    @Test
    public void shouldHaveCorrectTaxCode() {
        try {
            processFile(getI0160Message_withTaxCodeNode());
            findNodeCharacteristics("G5-T01");
            assertEquals("1", nodeCharacteristics.getVatTaxCode());
        } catch (InterruptedException e) {
            e.printStackTrace();
            fail();
        }
    }

    private void processFile(final String fileName) throws InterruptedException {
        jmsTemplate.convertAndSend(MQ_CONTAINER_EXTENSION.getQueueName(), fileName);
        waitForCompletion(5000, 5000);
    }

    private void waitForCompletion(int sendMessageDelay, int receiveMessageDelay) throws InterruptedException {
        await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
                .until(testConfig::hasReceivedMessages);
        Thread.sleep(receiveMessageDelay);  //additional wait for messages to be processed and database populated
    }

    private void findNodeCharacteristics(final String id) {
        nodeCharacteristics = nodeCharacteristicsRepository.findById(id).orElse(null);
    }

    private void assertNodeCharacteristicsDoesNotExist(final String id) {
        findNodeCharacteristics(id);
        assertNull(nodeCharacteristics);
    }


    private void assertRepositoryHasSize(final int size) {
        assertEquals(size, nodeCharacteristicsRepository.count());
    }

    private void assertNodeCharacteristicsGiftReceiptForTrue() {
        assertTrue(nodeCharacteristics.getGiftReceipt());
    }

    private void assertNodeCharacteristicsGiftReceiptForFalse() {
        assertTrue(!nodeCharacteristics.getGiftReceipt());
    }

    private void assertNodeCharacteristicsValuesWithOutAttributes() {
        assertTrue(!nodeCharacteristics.getGiftReceipt());
        assertNull(nodeCharacteristics.getWasteDiscountPerc());
    }

    private void assertNodeCharactesristicsContainsWasteDiscount() {
        assertTrue(nodeCharacteristics.getWasteDiscountPerc().equals(NODE_CHARACTERISTICS_WASTE_DISCOUNT_PERC));
    }

    private void assertNodeCharactesristicsNotContainWasteDiscount() {
        assertNull(nodeCharacteristics.getWasteDiscountPerc());
    }

    private void assertNodeCharacteristicsContainsReportingSequenceNumber() {
        assertTrue(nodeCharacteristics.getReportSeqNr().equals(NODE_CHARACTERISTICS_REPORTING_SEQUENCE_NUMBER));
    }



    public void assertHeaderAuditValues(String messageId, String lastUpdatedSource, String sourceTrandactionId) {
        NodeCharacteristics nodeCharacteristics = nodeCharacteristicsRepository.findById(NODE_CHARACTERISTICS_ID).orElse(null);

        assertEquals(nodeCharacteristics.getMessageId(), messageId);
        assertEquals(nodeCharacteristics.getLastUpdatedSource(), Instant.parse(lastUpdatedSource + "Z"));
        assertEquals(nodeCharacteristics.getSourceTransactionId(), sourceTrandactionId);
        assertNotNull(nodeCharacteristics.getLastUpdated());
    }

    private void assertTimeBetween(Instant time, Instant startTime, Instant endTime) {
        assertNotNull(time);
        assertFalse(time.isBefore(startTime));
        assertFalse(time.isAfter(endTime));
    }

    private void assertNodeHasNoCharacteristics() {
        assertNull(nodeCharacteristics.getAttributes());
    }

    private void assertNodeHasNumberOfCharacteristics(final int characteristics) {
        assertEquals(characteristics, nodeCharacteristics.getAttributes().size());
    }

    private void assertNodeContainsAttribute(final NodeAttribute attribute) {
        assertTrue(nodeCharacteristics.getAttributes().contains(attribute));
    }
}

