package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MongoConfig;
import com.marksandspencer.stack.configuration.SecurityConfig;
import com.marksandspencer.stack.domain.Placeholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.stack.repository.ProductHierarchyRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {ApplicationConfig.class, SecurityConfig.class, MongoConfig.class})
public class StackTest {

	private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

	private static final String MESSAGE_XML_FILENAME = "I160_cdf.xml";

	private static final String PATH_BASE = "/api/producthierarchy";

	private static final String PATH_LEVELS = "/v1/nodes/levels/";

	private static final String PATH_PARENT = "/parents/levels/";

	private static final String HIERARCHY_LEVEL_CHILD = "08";

	private static final String HIERARCHY_LEVEL_PARENT = "03";

	private static final String TEST_NODE_ID = "TEST_NODE_ID";

	private static final int POLLING_INTERVAL_MS = 5000;

	@Autowired
	private ApplicationConfig applicationConfig;

	@Autowired
	private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

	private MongoRepository repository;

	@Autowired
	private HttpUtils httpUtils;

	@Autowired
	private JmsTemplate jmsTemplate;

	@Value("${wait.time}")
	private int WAIT_TIME;

	@Value("${mq.queue.nodes}")
	private String QUEUE_NODES;

	@Value("${mq.queue.characteristics}")
	private String QUEUE_CHARACTERISTICS;

	@Autowired
	private ProductHierarchyRepository productHierarchyRepository;

	private String baseApiPath;

	private JsonNode expected;

	private Document document;

	private HttpResponse response;

	@Before
	public void setup() {
		baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
	}

	@After
	public void tearDown() {
		repository.delete(TEST_NODE_ID);
	}

	@Test
	public void shouldGetNodeWhenMessageIsPushedToMQ() throws Exception {
		forProductHierarchy();
		useXmlFromFile(MESSAGE_XML_FILENAME);
		expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

		assertExpectedNotInDatabase();

		sendToMQ();
		pollRequests(PATH_LEVELS + HIERARCHY_LEVEL_CHILD + "/" + TEST_NODE_ID + PATH_PARENT + HIERARCHY_LEVEL_PARENT);

		assertResponseAsExpected();
	}

	@Test
	public void shouldGetNodeCharacteristicsWhenMessageIsPushedToMQ() throws Exception {
		forProductHierarchyCharacteristics();
		useXmlFromFile(MESSAGE_XML_FILENAME);

		assertExpectedNotInDatabase();

		sendToMQ();
		Placeholder element = pollDatabaseForExpected();

		assertNotNull(element);
	}

	private void forProductHierarchy() {
		setRepository(productHierarchyRepository);
		setMqQueue(QUEUE_NODES);
	}

	private void forProductHierarchyCharacteristics() {
		setRepository(productHierarchyCharacteristicsRepository);
		setMqQueue(QUEUE_CHARACTERISTICS);
	}

	private void setRepository(final MongoRepository repository) {
		this.repository = repository;
	}

	private void setMqQueue(final String queue) {
		jmsTemplate.setDefaultDestinationName(queue);
	}

	private void expectFromFile(final String fileName) {
		expected = getJsonFromFile(fileName);
	}

	private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
		document = getDocumentFromFile(fileName);
	}

	private void sendToMQ() throws TransformerException {
		final String message = serialize(document);
		jmsTemplate.send(session -> session.createTextMessage(message));
	}

	private Instant getCurrentTime() {
		return Instant.now();
	}

	private boolean isSuccessfulResponse() {
		return response != null && isResponseStatusSuccess();
	}

	private Placeholder pollDatabaseForExpected() throws InterruptedException {
		Placeholder element = null;
		Instant start = getCurrentTime();
		Instant expired = start.plus(WAIT_TIME, ChronoUnit.SECONDS);

		System.out.println("Asleep");
		while (element == null && expired.isAfter(getCurrentTime())) {
			element = (Placeholder) repository.findOne(TEST_NODE_ID);
			Thread.sleep(POLLING_INTERVAL_MS);
		}
		System.out.println("Awake");
		return element;
	}

	private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
		Instant start = getCurrentTime();
		Instant expired = start.plus(WAIT_TIME, ChronoUnit.SECONDS);

		System.out.println("Asleep");
		while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
			sendRequest(path);
			Thread.sleep(POLLING_INTERVAL_MS);
		}
		System.out.println("Awake");
	}

	private void sendRequest(final String path) throws AuthenticationException, IOException {
		response = httpUtils.sendRequest(baseApiPath + path);
	}

	private void assertExpectedNotInDatabase() {
		final Placeholder node = (Placeholder) repository.findOne(TEST_NODE_ID);
		assertNull(node);
	}

	private void assertResponseAsExpected() throws IOException {
		assertResponseStatusIsSuccess();
		assertResponseFieldsAsExpected();
	}

	private void assertResponseStatusIsSuccess() {
		assertTrue(isResponseStatusSuccess());
	}

	private void assertResponseFieldsAsExpected() throws IOException {
		final JsonNode json = getJsonFromHttpResponse(response);
		assertEquals(expected, json);
	}

	private boolean isResponseStatusSuccess() {
		return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
	}

}