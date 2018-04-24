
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
public class JmsPrimaryConfig {
	@Value("${mq.host1}")
	private String host1;

	@Value("${mq.queue-manager1}")
	private String queueManager1;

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



	@Bean("jmsTemplate1")
	public JmsTemplate jmsTemplate1() throws JMSException {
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



	@Bean("ConnectionFactoryAdapter1")
	UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter1(@Qualifier("ConnectionFactory1") MQQueueConnectionFactory mqQueueConnectionFactory1) {
		UserCredentialsConnectionFactoryAdapter userCredentialsConnectionFactoryAdapter = new UserCredentialsConnectionFactoryAdapter();
		userCredentialsConnectionFactoryAdapter.setUsername(username);
		userCredentialsConnectionFactoryAdapter.setPassword(password);
		userCredentialsConnectionFactoryAdapter.setTargetConnectionFactory(mqQueueConnectionFactory1);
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



	@Bean("transactionManager1")
	public PlatformTransactionManager transactionManager1(@Qualifier("cachingConnection1") CachingConnectionFactory cachingConnectionFactory1) {
		JmsTransactionManager jmsTransactionManager = new JmsTransactionManager();
		jmsTransactionManager.setConnectionFactory(cachingConnectionFactory1);
		return jmsTransactionManager;
	}

	@Bean("jmsOperations1")
	@Primary
	public JmsOperations jmsOperations1(@Qualifier("cachingConnection1") CachingConnectionFactory cachingConnectionFactory1) {
		JmsTemplate jmsTemplate = new JmsTemplate(cachingConnectionFactory1);
		jmsTemplate.setReceiveTimeout(receiveTimeout);
		return jmsTemplate;
	}

	@Bean
	public Consumer<String> messageConsumer() {
		return System.out::println;
	}
}