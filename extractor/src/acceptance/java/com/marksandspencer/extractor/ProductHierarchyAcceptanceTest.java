package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.NodeData;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.factory.ProductHierarchyFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Ignore;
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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class ProductHierarchyAcceptanceTest {

    @Autowired
    private Listener listener;

    @Resource
    private ProductHierarchyRepository productHierarchyRepository;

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

    @Test
    @Ignore //TODO - re-write these tests using embedded mq as we are nolonger using kafka
    public void runTestsInSpecificOrder() throws Exception {
        Thread.sleep(10000);
        insertNewHierarchies();
        listener.resetLatch();
        Thread.sleep(10000);
        deleteThreeOldHierarchyLevel8Children();
        listener.resetLatch();
        Thread.sleep(10000);
        updateExistingHierarchyParentChanged();
    }

    @Ignore //TODO - re-write these tests using embedded mq as we are nolonger using kafka
    public void insertNewHierarchies() throws Exception {
        assertEquals(0, productHierarchyRepository.count());
        //Thread.sleep(18000);
        putMessageOnKafka(topic, productHierarchyCompleteMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);

        assertEquals(41, productHierarchyRepository.count());

        //check parent for product that will be updated in later test
        ProductHierarchy productHierarchy = productHierarchyRepository.findOne("F8-F011088");
        assertTrue(productHierarchy.getParents().contains(new NodeData("F7-F011103", "07" , "Eggs" )));
    }

    @Ignore //TODO - re-write these tests using embedded mq as we are nolonger using kafka
    public void deleteThreeOldHierarchyLevel8Children() throws Exception {
        putMessageOnKafka(topic, productHierarchyDeleteMessage);

        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);

        assertEquals(38, productHierarchyRepository.count());
        assertNull(productHierarchyRepository.findOne("F8-F135697"));  // this one was in the upload from the first test file but is now deleted
        assertNull(productHierarchyRepository.findOne("F8-F138038"));  // this one was in the upload from the first test file but is now deleted
        assertNull(productHierarchyRepository.findOne("F8-F138056"));  // this one was in the upload from the first test file but is now deleted
    }

    @Ignore //TODO - re-write these tests using embedded mq as we are nolonger using kafka
    public void updateExistingHierarchyParentChanged() throws Exception {
        putMessageOnKafka(topic, productHierarchyUpdateMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);

        // check that new parent has been updated
        ProductHierarchy updatedProductHierarchy = productHierarchyRepository.findOne("F8-F011088");
        assertTrue(updatedProductHierarchy.getParents().contains(new NodeData("G7-T35319", "07" , "Design Bedsets" )));

        // The update file only has one child node of level 8, as we do a complete refresh there should only be one doc in mongo
        assertEquals(1, productHierarchyRepository.count());
    }

    @After
    public void tearDown() throws Exception {
        productHierarchyRepository.delete(productHierarchyRepository.findAll());
    }


    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        template.send(topic, message);
    }

}

