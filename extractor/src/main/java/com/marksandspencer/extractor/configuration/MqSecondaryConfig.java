
package com.marksandspencer.extractor.configuration;

import com.ibm.mq.jms.MQQueueConnectionFactory;
import com.ibm.msg.client.wmq.WMQConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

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
	public DefaultJmsListenerContainerFactory defaultJmsListenerContainerFactory2(PlatformTransactionManager transactionManager, ConnectionFactory mqQueueConnectionFactory) {
		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		factory.setConnectionFactory(mqQueueConnectionFactory);
		factory.setTransactionManager(transactionManager);
		factory.setConcurrency("5-10");
		factory.setSessionAcknowledgeMode(Session.CLIENT_ACKNOWLEDGE);
		factory.setSessionTransacted(true);
		return factory;
	}


	@Bean
	public JmsTemplate jmsTemplate() throws JMSException {
		final JmsTemplate template = new JmsTemplate();
		template.setConnectionFactory(mqQueueConnectionFactory());
		return template;
	}

	@Bean
	@Primary
	public MQQueueConnectionFactory mqQueueConnectionFactory() throws JMSException {
		MQQueueConnectionFactory mqQueueConnectionFactory = new MQQueueConnectionFactory();
		mqQueueConnectionFactory.setHostName(host2);
		mqQueueConnectionFactory.setTransportType(WMQConstants.WMQ_CM_CLIENT);
		mqQueueConnectionFactory.setCCSID(1208);
		mqQueueConnectionFactory.setChannel(channel);
		mqQueueConnectionFactory.setPort(port);
		mqQueueConnectionFactory.setQueueManager(queueManager2);
		return mqQueueConnectionFactory;
	}

	@Bean
	UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter(MQQueueConnectionFactory mqQueueConnectionFactory1) {
		UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter = new UserCredentialsConnectionFactoryAdapter();
		userCredentialsConnectionFactoryAdapter.setUsername(username);
		userCredentialsConnectionFactoryAdapter.setPassword(password);
		userCredentialsConnectionFactoryAdapter.setTargetConnectionFactory(mqQueueConnectionFactory1);
		return userCredentialsConnectionFactoryAdapter;
	}

	@Bean
	public CachingConnectionFactory cachingConnectionFactory(UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter) {
		CachingConnectionFactory cachingConnectionFactory = new CachingConnectionFactory();
		cachingConnectionFactory.setTargetConnectionFactory(userCredentialsConnectionFactoryAdapter);
		cachingConnectionFactory.setSessionCacheSize(500);
		cachingConnectionFactory.setReconnectOnException(true);
		return cachingConnectionFactory;
	}

	@Bean
	public PlatformTransactionManager transactionManager(CachingConnectionFactory cachingConnectionFactory) {
		JmsTransactionManager jmsTransactionManager = new JmsTransactionManager();
		jmsTransactionManager.setConnectionFactory(cachingConnectionFactory);
		return jmsTransactionManager;
	}

	@Bean
	public JmsOperations jmsOperations(CachingConnectionFactory cachingConnectionFactory) {
		JmsTemplate jmsTemplate = new JmsTemplate(cachingConnectionFactory);
		jmsTemplate.setReceiveTimeout(receiveTimeout);
		return jmsTemplate;
	}

	@Bean
	public Consumer<String> messageConsumer() {
		return System.out::println;
	}

}
