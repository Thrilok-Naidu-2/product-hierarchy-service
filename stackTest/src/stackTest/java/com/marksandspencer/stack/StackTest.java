package com.marksandspencer.stack;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import junit.framework.TestCase;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;

import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URL;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = { ApplicationConfig.class, SecurityConfig.class })
public class StackTest {

	@Autowired
	private SecurityConfig securityConfig;

	@Autowired
	private ApplicationConfig applicationConfig;

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private JmsTemplate jmsTemplate;

	private String baseApiPath;

	private URL sampleResourceUri;

	private String sampleNodeIdValue;

	private String dynamicAttributeValue;

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		baseApiPath = applicationConfig.getEndpoint() + "/api/producthierarchy/v1/";
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		sampleResourceUri = StackTest.class.getClassLoader().getResource("partial-extract.xml");
		sampleNodeIdValue = "TEST_NODE_ID";
		dynamicAttributeValue = DateTime.now(DateTimeZone.UTC).toString();
	}

	@Test
	public void testPushMessageGetProductHierarchy() throws JMSException {
		final String editedMessage = getModifiedXmlFile();
		// push MQ message
		simpleSend(editedMessage);
		// ensure message has fed through by waiting
		timeWait();
		// verify that database inserted/updated by checking the level 3 parent node has the description updated with the correct timestamp
		given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(baseApiPath + "nodes/levels/08/" + sampleNodeIdValue + "/parents/levels/03")
				.then().statusCode(HttpStatus.OK.value())
				.and().body("parent.description", equalTo(dynamicAttributeValue));
	}

	private void simpleSend(final String editedMessage) {
		jmsTemplate.send(new MessageCreator() {
			public Message createMessage(final Session session) throws JMSException {
				return session.createTextMessage(editedMessage);
			}
		});
	}

	private String getModifiedXmlFile() {
		try {
			final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			final DocumentBuilder db = dbf.newDocumentBuilder();
			final Document doc = db.parse(sampleResourceUri.getPath());

			NodeList nodes = doc.getElementsByTagName("ArtHierNode");

			// If this line below fails due to a null pointer then doc did not parse the xml properly. Try replacing & and line breaks.
			//providing we can find the LongText then replace it with a timestamp in order to perform assertion that data inserted correctly

			Node nodeLongtext = null;
			try {
				nodeLongtext  = doc.getElementsByTagName("ArtHierNode").item(1).getLastChild().getFirstChild().getNextSibling();
				nodeLongtext.setTextContent(dynamicAttributeValue);
			} catch ( NullPointerException npe ) {
				npe.printStackTrace();
				// do not set longText if it doesn't exist
			}

			final StringWriter writer = new StringWriter();
			TransformerFactory.newInstance().newTransformer().transform(new DOMSource(doc), new StreamResult(writer));
			return writer.getBuffer().toString();
		} catch (SAXException | IOException | ParserConfigurationException | TransformerException e) {
			e.printStackTrace();
			TestCase.fail();
		}
		return "";
	}

	private void timeWait() {
		try {
			System.out.println("Sleeping");
			Thread.sleep(15000);
			System.out.println("Awake");
		} catch (InterruptedException e) {
			e.printStackTrace();
			TestCase.fail();
		}
	}


}
