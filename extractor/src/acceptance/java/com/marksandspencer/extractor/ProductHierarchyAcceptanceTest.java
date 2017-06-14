package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ProductHierarchyAcceptanceTest {

    @Autowired
    private Listener listener;

    @MockBean(name = "eventHubService")
    EventHubService eventHubService;

    @Autowired
    ProductHierarchyRepository productHierarchyRepository;

    private static KafkaTemplate<ProductHierarchy, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String productHierarchyCompleteMessage = ProductHierarchyFactory.getI0160Message_CompleteMessage();

    private final String productHierarchyUpdateMessage = ProductHierarchyFactory.getI0160Message_updateMessage();

    private final String productHierarchyDeleteMessage = ProductHierarchyFactory.getI0160Message_deleteMessage();


    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<ProductHierarchy, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    /*@Test
    public void processKafkaMessageForNewProductHierarchyShouldEmitEvents() throws Exception {
        putMessageOnKafka(topic, productHierarchyCompleteMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(2000);
        verify(eventHubService).sendEvent(anyString());
    }*/


    //TODO - add an insert db test
    @Test
    public void insertNewHierarchy() throws Exception {
        putMessageOnKafka(topic, productHierarchyCompleteMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(2000);
        assertThat(productHierarchyRepository.count() == 222);

    }

    //TODO - add an update test
    @Test
    public void updateExistingHierarchy() throws Exception {

    }

    //TODO add a hierarchy change test
    @Test
    public void deleteOldHierarchy() throws Exception {

    }







    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(10000);
        template.send(topic, message);
    }

}

