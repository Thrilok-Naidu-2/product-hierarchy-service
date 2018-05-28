package com.marksandspencer.extractor;


import com.marksandspencer.extractor.config.TestMqConfig;
import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.configuration.SecurityConfig;
import com.marksandspencer.extractor.domain.persistence.NodeAttribute;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.factory.DefaultTaxCodeRecordFactory;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.NodeCharacteristicsDeletionHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.mq.MqListener;
import com.marksandspencer.extractor.mq.MqPrimaryListener;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.netflix.hystrix.Hystrix;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import javax.inject.Inject;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.extractor.factory.ProductHierarchyFactory.getI0160Message_withTaxCodeNode;
import static junit.framework.TestCase.assertNotNull;
import static org.awaitility.Awaitility.await;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT, classes = {TestMqConfig.class, ApplicationConfig.class, SecurityConfig.class, MqListener.class, MqPrimaryListener.class, NodeCharacteristicsDeletionHandler.class, NodeCharacteristicsUpdateHandler.class}, properties = {"spring.artemis.mode=embedded"})
@EnableAutoConfiguration
@ActiveProfiles("test")
@EnableJms
@DirtiesContext
public class NodeCharacteristicsMqAcceptanceTest {

	@Resource
	private NodeCharacteristicsRepository nodeCharacteristicsRepository;

	@Autowired
	private JmsTemplate jmsTemplate;

	@Inject
	private TestMqConfig testConfig;

	@Autowired
	private DefaultTaxCodeService defaultTaxCodeService;

	@Value("${mq.queue}")
	private String queue;

	private static final String nodeCharacteristicsCompleteMessage = ProductHierarchyFactory.getI0160Message_CompleteMessage();

	private static final String nodeCharacteristicsCompleteMessageWithTaxCodeNode = ProductHierarchyFactory.getI0160Message_CompleteMessage();

	private static final String nodeCharacteristicsCompleteMessageWithoutAuditFields = ProductHierarchyFactory.getI0160Message_CompleteMessageWithoutAuditParams();

	private final String nodeCharacteristicsUpdateMessage = ProductHierarchyFactory.getI0160Message_updateMessage();

	private final String nodeCharacteristicsDeleteMessage = ProductHierarchyFactory.getI0160Message_deleteMessage();

	private final String nodeCharacteristicsCharacteristicsDeletedMessage = ProductHierarchyFactory.getI0160Message_characteristicsDeletedMessage();

	private NodeCharacteristics nodeCharacteristics;

	private static final String NODE_CHARACTERISTICS_ID = "F5-F05";

	private static final String NODE_CHARACTERISTICS_ZERO_ATTRIBUTES_ID = "F3-EX07";

	private static final String NODE_CHARACTERISTICS_STAFF_DISCOUNT_GIFT_RECEIPT_TRUE = "F5-F02";

	private static final String NODE_CHARACTERISTICS_STAFF_DISCOUNT_GIFT_RECEIPT_FALSE = "F4-MM26";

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


	@Before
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

	@After
	public void tearDown() throws Exception {
		nodeCharacteristicsRepository.delete(nodeCharacteristicsRepository.findAll());
	}

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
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
	public void testNodeStaffDiscountAndGiftReceipt_ValidValues() throws Exception {
		processFile(nodeCharacteristicsCompleteMessage);
		findNodeCharacteristics(NODE_CHARACTERISTICS_STAFF_DISCOUNT_GIFT_RECEIPT_TRUE);
		assertNodeCharacteristicsStaffDiscountAndGiftReceiptForTrue();
	}

	@Test
	public void testNodeStaffDiscountAndGiftReceipt_InValidValues() throws Exception {
		processFile(nodeCharacteristicsCompleteMessage);
		findNodeCharacteristics(NODE_CHARACTERISTICS_STAFF_DISCOUNT_GIFT_RECEIPT_FALSE);
		assertNodeCharacteristicsStaffDiscountAndGiftReceiptForFalse();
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
		Instant lastUpdated = nodeCharacteristicsRepository.findOne(NODE_CHARACTERISTICS_ID).getLastUpdated();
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
		jmsTemplate.convertAndSend(queue, fileName);
		waitForCompletion(5000, 5000);
	}

	private void waitForCompletion(int sendMessageDelay, int receiveMessageDelay) throws InterruptedException {
		await().atMost(sendMessageDelay, TimeUnit.MILLISECONDS)
				.until(testConfig::hasReceivedMessages);
		Thread.sleep(receiveMessageDelay);  //additional wait for messages to be processed and database populated
	}

	private void findNodeCharacteristics(final String id) {
		nodeCharacteristics = nodeCharacteristicsRepository.findOne(id);
	}

	private void assertNodeCharacteristicsDoesNotExist(final String id) {
		findNodeCharacteristics(id);
		assertNull(nodeCharacteristics);
	}


	private void assertRepositoryHasSize(final int size) {
		assertEquals(size, nodeCharacteristicsRepository.count());
	}

	private void assertNodeCharacteristicsStaffDiscountAndGiftReceiptForTrue() {
		assertNotNull(nodeCharacteristics.getStaffDiscount());
		assertTrue(nodeCharacteristics.getGiftReceipt());
	}

	private void assertNodeCharacteristicsStaffDiscountAndGiftReceiptForFalse() {
		assertNotNull(nodeCharacteristics.getStaffDiscount());
		assertTrue(!nodeCharacteristics.getGiftReceipt());
	}

	private void assertNodeCharacteristicsValuesWithOutAttributes() {

		assertNotNull(nodeCharacteristics.getStaffDiscount());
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
		NodeCharacteristics nodeCharacteristics = nodeCharacteristicsRepository.findOne(NODE_CHARACTERISTICS_ID);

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

