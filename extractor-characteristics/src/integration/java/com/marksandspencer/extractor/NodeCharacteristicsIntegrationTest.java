package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.factory.NodeCharacteristicsFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import org.junit.After;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class NodeCharacteristicsIntegrationTest {
    private static final String NODE_ID = "G6-T3535";

    @Resource
    private NodeCharacteristicsRepository nodeCharacteristicsRepository;

    @Autowired
    private Listener listener;

    @Autowired
    I0160Parser i0160Parser;


    private static KafkaTemplate<NodeCharacteristics, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String nodeCharacteristicsMessage = NodeCharacteristicsFactory.getI0160Message_CompleteMessage();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<NodeCharacteristics, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, nodeCharacteristicsMessage);
        assertEquals(27, nodeCharacteristicsRepository.count());
        assertTrue(nodeCharacteristicsRepository.exists(NODE_ID));
    }

    @After
    public void tearDown() {
        nodeCharacteristicsRepository.delete(nodeCharacteristicsRepository.findAll());
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

}
