package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.ibm.mq.jakarta.jms.MQQueueConnectionFactory;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.MqPrimaryConfig;
import com.marksandspencer.stack.domain.Placeholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.ProductHierarchyCharacteristicsRepository;
import com.marksandspencer.stack.repository.ProductHierarchyRepository;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.auth.AuthenticationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonNodeFromObject;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the MQ -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext
@SpringBootTest(classes = {ApplicationConfig.class, MqPrimaryConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_RESULT_CHARACTERISTICS_JSON_FILENAME = "expected_result_characteristics.json";

    private static final String MESSAGE_XML_FILENAME = "I160_prod_latest_formatted.xml";

    private static final String PATH_BASE = "/api/producthierarchy";

    private static final String PATH_LEVELS = "/v1/nodes/levels/";

    private static final String PATH_PARENT = "/parents/levels/";

    private static final String HIERARCHY_LEVEL_CHILD = "08";

    private static final String HIERARCHY_LEVEL_PARENT = "03";

    private static final String TEST_NODE_ID = "TEST_NODE_ID";

    private static final int POLLING_INTERVAL_MS = 150000;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private MQQueueConnectionFactory mqQueueConnectionFactory;

    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    private MongoRepository repository;

    @Autowired
    private HttpUtils httpUtils;

    @Autowired
    private JmsTemplate jmsTemplate1;

    @Autowired
    private JmsTemplate jmsTemplate2;


    @Value("${wait.time}")
    private int waitTime;

    @Value("${mq.queue.nodes}")
    private String queueNodes;

    @Value("${mq.queue.characteristics}")
    private String queueCharacteristics;

    @Autowired
    private ProductHierarchyRepository productHierarchyRepository;

    private String baseApiPath;

    private JsonNode expected;

    private Document document;

    private Placeholder databaseObject;

    private HttpResponse response;

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @AfterEach
    public void tearDown() {
        repository.deleteById(TEST_NODE_ID);
    }

    @Disabled
    @Test
    public void shouldGetNodeWhenMessageIsPushedToMQ1() throws Exception {
        forProductHierarchy1();
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ1();
        assertExpectedInDatabaseAfterWaiting();
        requestService(PATH_LEVELS + HIERARCHY_LEVEL_CHILD + "/" + TEST_NODE_ID + PATH_PARENT + HIERARCHY_LEVEL_PARENT);
        assertResponseAsExpected();
    }

    @Disabled
    @Test
    public void shouldGetNodeWhenMessageIsPushedToMQ2() throws Exception {
        forProductHierarchy2();
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ2();
        assertExpectedInDatabaseAfterWaiting();
        requestService(PATH_LEVELS + HIERARCHY_LEVEL_CHILD + "/" + TEST_NODE_ID + PATH_PARENT + HIERARCHY_LEVEL_PARENT);
        assertResponseAsExpected();
    }

    @Test
    public void shouldGetNodeCharacteristicsWhenMessageIsPushedToMQ1() throws Exception {
        forProductHierarchyCharacteristics1();
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_CHARACTERISTICS_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ1();
        assertExpectedInDatabaseAfterWaiting();
        assertDatabaseObjectAsExpected();
    }

    @Test
    public void shouldGetNodeCharacteristicsWhenMessageIsPushedToMQ2() throws Exception {
        forProductHierarchyCharacteristics2();
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_CHARACTERISTICS_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToMQ2();
        assertExpectedInDatabaseAfterWaiting();
        assertDatabaseObjectAsExpected();
    }


    private void forProductHierarchy1() {
        setRepository(productHierarchyRepository);
        setMqQueue1(queueNodes);
    }

    private void forProductHierarchyCharacteristics1() {
        setRepository(productHierarchyCharacteristicsRepository);
        setMqQueue1(queueCharacteristics);
    }

    private void forProductHierarchy2() {
        setRepository(productHierarchyRepository);
        setMqQueue2(queueNodes);
    }

    private void forProductHierarchyCharacteristics2() {
        setRepository(productHierarchyCharacteristicsRepository);
        setMqQueue2(queueCharacteristics);
    }

    private void setRepository(final MongoRepository repository) {
        this.repository = repository;
    }

    private void setMqQueue1(final String queue) {
        jmsTemplate1.setDefaultDestinationName(queue);
    }

    private void setMqQueue2(final String queue) {
        jmsTemplate2.setDefaultDestinationName(queue);
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToMQ1() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate1.send(session -> session.createTextMessage(message));
    }

    private void sendToMQ2() throws TransformerException {
        final String message = serialize(document);
        jmsTemplate2.send(session -> session.createTextMessage(message));
    }

    private void assertExpectedInDatabaseAfterWaiting() throws Exception {
        pollDatabaseForElement();
        assertNotNull(databaseObject);
    }

    private void pollDatabaseForElement() throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        System.out.println("Asleep");
        while (databaseObject == null && expired.isAfter(getCurrentTime())) {
            databaseObject = requestDatabase();
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        System.out.println("Awake" + databaseObject.toString());
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private Placeholder requestDatabase() {
        return (Placeholder) repository.findById(TEST_NODE_ID).orElse(null);
    }

    private void requestService(final String path) throws AuthenticationException, IOException, InterruptedException {
        Thread.sleep(60000);
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        Placeholder node = (Placeholder) repository.findById(TEST_NODE_ID).orElse(null);

        if (node != null) {
            System.out.println("WARNING:Node '" + node.getValue() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            repository.deleteById(TEST_NODE_ID);
        }

        node = (Placeholder)  repository.findById(TEST_NODE_ID).orElse(null);
        assertNull(node);
    }

    private void assertResponseAsExpected() throws IOException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertDatabaseObjectAsExpected() {
        assertDatabaseObjectFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException {
        final JsonNode json = getJsonFromHttpResponse(response);
        assertEquals(expected, json);
    }

    private void assertDatabaseObjectFieldsAsExpected() {
        final JsonNode json = getJsonNodeFromObject(databaseObject);
        assertEquals(expected, json);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.SC_OK;
    }
}
