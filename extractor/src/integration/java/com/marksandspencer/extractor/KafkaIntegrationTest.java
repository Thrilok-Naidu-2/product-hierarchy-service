package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import org.junit.After;
import org.junit.AfterClass;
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
import org.springframework.test.context.junit4.SpringRunner;
import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for the Kafka -> MongoDB connection.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {
    @Resource
    private ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    private Listener listener;

    @Autowired
    private ProductHierarchyUpdateHandler productHierarchyUpdateHandler;

    @Autowired
    I0160Parser i0160Parser;


    private static KafkaTemplate<ProductHierarchy, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String productHierarchyMessage = ProductHierarchyFactory.getI0160Message_CompleteMessage();


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<ProductHierarchy, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, productHierarchyMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(1000);
        System.out.println("***** content of repo is ***** " + productHierarchyRepository.findAll());
        assertThat(productHierarchyRepository.count() > 1);
        assertThat(productHierarchyRepository.exists("G8-T3542T"));
    }

    @AfterClass
    public static void tearDownAfterClass() throws Exception {
        Thread.sleep(10000);
    }


    @After
    public void tearDown() {
        listener.resetLatch();
        //TODO - fix this - when it runs on the dev database all our test data gets wiped! will be fixed shortly when we put embedded mongo into tests
        //productHierarchyRepository.delete(productHierarchyRepository.findAll());
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);

    }



}
