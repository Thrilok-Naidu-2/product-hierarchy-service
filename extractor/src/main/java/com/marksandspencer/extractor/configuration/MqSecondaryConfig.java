
package com.marksandspencer.extractor.configuration;

import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.connection.JmsTransactionManager;
import org.springframework.jms.connection.UserCredentialsConnectionFactoryAdapter;
import org.springframework.jms.core.JmsOperations;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Session;
import java.util.function.Consumer;

@Configuration
@EnableJms
@EnableTransactionManagement
@Profile({"dev", "stage"})
public class MqSecondaryConfig {

    @Value("${mq.host2}")
    private String host2;

    @Value("${mq.queue-manager2}")
    private String queueManager2;

    @Value("${mq.port}")
    private Integer port;

    @Value("${mq.channel}")
    private String channel;

    @Value("${mq.username}")
    private String username;

    @Value("${mq.password}")
    private String password;

    @Value("${mq.queue}")
    private String queue;

    @Value("${mq.receive-timeout}")
    private long receiveTimeout;


    @Bean
    public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory2(@Qualifier("transactionManager2") PlatformTransactionManager transactionManager, @Qualifier("ConnectionFactory2") ConnectionFactory mqQueueConnectionFactory2) {
        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
        factory.setConnectionFactory(mqQueueConnectionFactory2);
        factory.setTransactionManager(transactionManager);
        factory.setConcurrency("5-10");
        factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
        factory.setSessionTransacted(true);
        return factory;
    }


    @Bean("jmsTemplate2")
    public JmsTemplate jmsTemplate2() throws JMSException {
        final JmsTemplate template = new JmsTemplate();
        template.setConnectionFactory(mqQueueConnectionFactory2());
        return template;
    }




    @Bean("ConnectionFactory2")
    public MQQueueConnectionFactory mqQueueConnectionFactory2() throws JMSException {
        MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
        mqQueueConnectionFactory.setHostName(host2);
        mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
        mqQueueConnectionFactory.setCCSID(1208);
        mqQueueConnectionFactory.setChannel(channel);
        mqQueueConnectionFactory.setPort(port);
        mqQueueConnectionFactory.setQueueManager(queueManager2);


        return mqQueueConnectionFactory;
    }




    @Bean("ConnectionFactoryAdapter2")
    UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter2(@Qualifier("ConnectionFactory2") MQQueueConnectionFactory mqQueueConnectionFactory2) {
        UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter = new UserCredentialsConnectionFactoryAdapter();
        userCredentialsConnectionFactoryAdapter.setUsername(username);
        userCredentialsConnectionFactoryAdapter.setPassword(password);
        userCredentialsConnectionFactoryAdapter.setTargetConnectionFactory(mqQueueConnectionFactory2);
        return userCredentialsConnectionFactoryAdapter;
    }




    @Bean("cachingConnection2")
    public CachingConnectionFactory cachingConnectionFactory2(@Qualifier("ConnectionFactoryAdapter2") UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter2) {
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory();
        cachingConnectionFactory.setTargetConnectionFactory(userCredentialsConnectionFactoryAdapter2);
        cachingConnectionFactory.setSessionCacheSize(500);
        cachingConnectionFactory.setReconnectOnException(true);
        return cachingConnectionFactory;
    }


    @Bean("transactionManager2")
    public PlatformTransactionManager transactionManager2(@Qualifier("cachingConnection2") CachingConnectionFactory cachingConnectionFactory2) {
        JmsTransactionManager jmsTransactionManager = new JmsTransactionManager();
        jmsTransactionManager.setConnectionFactory(cachingConnectionFactory2);
        return jmsTransactionManager;
    }




    @Bean("jmsOperations2")
    public JmsOperations jmsOperations2(@Qualifier("cachingConnection2") CachingConnectionFactory cachingConnectionFactory2) {
        JmsTemplate jmsTemplate = new JmsTemplate(cachingConnectionFactory2);
        jmsTemplate.setReceiveTimeout(receiveTimeout);
        return jmsTemplate;
    }


    @Bean
    public Consumer<String> messageConsumer() {
        return System.out::println;
    }
}
