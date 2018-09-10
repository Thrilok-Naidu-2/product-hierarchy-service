package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.ProductHierarchyTreeFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static junit.framework.TestCase.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("acceptanceTest")
@DirtiesContext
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

	@ClassRule
	public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

	private static KafkaTemplate<DataIntegrityResult, String> template;

	private List<ProductHierarchy> productHierarchyList = ProductHierarchyTreeFactory.buildProductHierarchyNodes(TOP_LEVEL, DEPTH, BREADTH);

	private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
		final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
		final DefaultKafkaProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@Before
	public void before() throws Exception {
		productHierarchyRepository.save(productHierarchyList);
	}

	@After
	public void tearDown() {
		final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();
		for (String id : ids) {
			dataIntegrityRepository.delete(id);
		}
		productHierarchyRepository.deleteAll();
	}

	@Test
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
		template.send(topic, message);
		dataIntegrityExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		dataIntegrityExtractor.resetLatch();
	}

	private Set<String> getUniqueSourceTransactionIdsFromMessages() {
		final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
		return results.stream().map(result -> result.getSourceTransactionId()).collect(Collectors.toSet());
	}
}
