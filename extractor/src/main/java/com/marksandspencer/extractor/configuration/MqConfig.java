
package com.marksandspencer.extractor.configuration;

import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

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
public class MqConfig {
	@Value("${mq.host1}")
	private String host1;

    @Value("${mq.host2}")
    private String host2;

    @Value("${mq.queue-manager1}")
    private String queueManager1;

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
	public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory1(@Qualifier("transactionManager1") PlatformTransactionManager transactionManager, @Qualifier("ConnectionFactory1") ConnectionFactory mqQueueConnectionFactory1) {
		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		factory.setConnectionFactory(mqQueueConnectionFactory1);
		factory.setTransactionManager(transactionManager);
		factory.setConcurrency("5-10");
		factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
		factory.setSessionTransacted(true);
		return factory;
	}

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

	@Bean
	public JmsTemplate jmsTemplate() throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(mqQueueConnectionFactory1());
		return template;
	}


	@Bean("ConnectionFactory1")
	@Primary
	public MQQueueConnectionFactory mqQueueConnectionFactory1() throws JMSException {
		MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
		mqQueueConnectionFactory.setHostName(host1);
		mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		mqQueueConnectionFactory.setCCSID(1208);
		mqQueueConnectionFactory.setChannel(channel);
		mqQueueConnectionFactory.setPort(port);
		mqQueueConnectionFactory.setQueueManager(queueManager1);


		return mqQueueConnectionFactory;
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


    @Bean("ConnectionFactoryAdapter1")
	UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter1(@Qualifier("ConnectionFactory1") MQQueueConnectionFactory mqQueueConnectionFactory1) {
		UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter = new UserCredentialsConnectionFactoryAdapter();
		userCredentialsConnectionFactoryAdapter.setUsername(username);
		userCredentialsConnectionFactoryAdapter.setPassword(password);
		userCredentialsConnectionFactoryAdapter.setTargetConnectionFactory(mqQueueConnectionFactory1);
		return userCredentialsConnectionFactoryAdapter;
	}

    @Bean("ConnectionFactoryAdapter2")
    UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter2(@Qualifier("ConnectionFactory2") MQQueueConnectionFactory mqQueueConnectionFactory2) {
        UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter = new UserCredentialsConnectionFactoryAdapter();
        userCredentialsConnectionFactoryAdapter.setUsername(username);
        userCredentialsConnectionFactoryAdapter.setPassword(password);
        userCredentialsConnectionFactoryAdapter.setTargetConnectionFactory(mqQueueConnectionFactory2);
        return userCredentialsConnectionFactoryAdapter;
    }



    @Bean("cachingConnection1")
	public CachingConnectionFactory cachingConnectionFactory1(@Qualifier("ConnectionFactoryAdapter1") UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter1) {
		CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory();
		cachingConnectionFactory.setTargetConnectionFactory(userCredentialsConnectionFactoryAdapter1);
		cachingConnectionFactory.setSessionCacheSize(500);
		cachingConnectionFactory.setReconnectOnException(true);
		return cachingConnectionFactory;
	}

    @Bean("cachingConnection2")
    public CachingConnectionFactory cachingConnectionFactory2(@Qualifier("ConnectionFactoryAdapter2") UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter2) {
        CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory();
        cachingConnectionFactory.setTargetConnectionFactory(userCredentialsConnectionFactoryAdapter2);
        cachingConnectionFactory.setSessionCacheSize(500);
        cachingConnectionFactory.setReconnectOnException(true);
        return cachingConnectionFactory;
    }

    @Bean("transactionManager1")
	public PlatformTransactionManager transactionManager1(@Qualifier("cachingConnection1") CachingConnectionFactory cachingConnectionFactory1) {
		JmsTransactionManager jmsTransactionManager = new JmsTransactionManager();
		jmsTransactionManager.setConnectionFactory(cachingConnectionFactory1);
		return jmsTransactionManager;
	}

    @Bean("transactionManager2")
    public PlatformTransactionManager transactionManager2(@Qualifier("cachingConnection2") CachingConnectionFactory cachingConnectionFactory2) {
        JmsTransactionManager jmsTransactionManager1 = new JmsTransactionManager();
        jmsTransactionManager1.setConnectionFactory(cachingConnectionFactory2);
        return jmsTransactionManager1;
    }

    @Bean
	public JmsOperations jmsOperations1(@Qualifier("cachingConnection1") CachingConnectionFactory cachingConnectionFactory1) {
		JmsTemplate jmsTemplate = new JmsTemplate(cachingConnectionFactory1);
		jmsTemplate.setReceiveTimeout(receiveTimeout);
		return jmsTemplate;
	}


    @Bean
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
