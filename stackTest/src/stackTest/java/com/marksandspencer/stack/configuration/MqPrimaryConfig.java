package com.marksandspencer.stack.configuration;

import com.ibm.mq.jakarta.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.jakarta.wmq.WMQConstants;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Session;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.function.Consumer;
import javax.net.ssl.SSLContext;

@Configuration
@EnableJms
@EnableTransactionManagement
public class MqPrimaryConfig {
    @Value("${mq.host}")
    private String host;

    @Value("${mq.queue.nodes}")
    private String queueNodes;

    @Value("${mq.queue.characteristics}")
    private String queueCharacteristics;

    @Value("${mq.queue-manager}")
    private String queueManager;

    @Value("${mq.port}")
    private Integer port;

    @Value("${mq.channel}")
    private String channel;

    @Value("${mq.receive-timeout}")
    private long receiveTimeout;

    @Value("${mq.sSLCipherSuite}")
    private String sSLCipherSuite;

    @Bean
    public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory1(@Qualifier("ConnectionFactory") ConnectionFactory mqQueueConnectionFactory1) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(mqQueueConnectionFactory1);
        factory.setConcurrency("5-10");
        factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
        factory.setSessionTransacted(true);
        return factory;
    }


    @Bean("jmsTemplate1")
    public JmsTemplate jmsTemplate1(SSLContext sslContext) throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory1(sslContext));
        template.setDefaultDestinationName(queueNodes);
        return template;
    }

    @Bean("jmsTemplate2")
    public JmsTemplate jmsTemplate2(SSLContext sslContext) throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory1(sslContext));
        template.setDefaultDestinationName(queueCharacteristics);
        return template;
    }


    @Bean("ConnectionFactory")
    @Primary
    public MQQueueConnectionFactory mqQueueConnectionFactory1(SSLContext sslContext) throws JMSException {
        MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
        mqQueueConnectionFactory.setConnectionNameList(host);
        mqQueueConnectionFactory.setHostName(host);
        mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        mqQueueConnectionFactory.setCCSID(1208);
        mqQueueConnectionFactory.setChannel(channel);
        mqQueueConnectionFactory.setPort(port);
        mqQueueConnectionFactory.setQueueManager(queueManager);
        mqQueueConnectionFactory.setSSLCipherSuite(sSLCipherSuite);
        mqQueueConnectionFactory.setSSLSocketFactory(sslContext.getSocketFactory());

        return mqQueueConnectionFactory;
    }

    @Bean
    public Consumer<String> messageConsumer() {
        return System.out::println;
    }
}