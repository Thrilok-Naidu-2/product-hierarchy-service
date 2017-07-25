package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.FileUtils;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;


import javax.jms.JMSException;
import javax.jms.TextMessage;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;


@Component
public class MqListener {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private JmsTemplate jmsTemplate;

	private Consumer<String> messageConsumer;

	private I0160Parser i0160Parser;

	private ProductHierarchyRepository repository;

	private ProductHierarchyUpdateHandler productHierarchyUpdateHandler;


	public MqListener(@Autowired JmsTemplate jmsTemplate, @Autowired Consumer<String> messageConsumer, @Autowired ProductHierarchyUpdateHandler productHierarchyUpdateHandler, @Autowired ProductHierarchyRepository productHierarchyRepository, I0160Parser i0160Parser) {
		this.jmsTemplate = jmsTemplate;
		this.messageConsumer = messageConsumer;
		this.productHierarchyUpdateHandler = productHierarchyUpdateHandler;
		this.repository = productHierarchyRepository;
		this.i0160Parser = i0160Parser;
	}


	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws JMSException {
		try {
			messageConsumer.accept(message.getText());
			List<ProductHierarchy> productHierarchyList = parseMessage(readMessage(message));

			// get a list of IDs. Doing this as the list.contains code will not work using List<ProductHierarchy> in the scenario where one of the parents has changed due to compared objects not being equal
			final List<String> productHierarchyIdList = productHierarchyList.stream().map(ProductHierarchy::getValue).collect(Collectors.toList());
			repository.findAll().stream().map(ProductHierarchy::getValue).filter(nodeValue -> !productHierarchyIdList.contains(nodeValue)).forEach(id -> productHierarchyUpdateHandler.deleteOldProductHierachy(id));

			productHierarchyUpdateHandler.processMessage(productHierarchyList);

		} finally {
			MDC.clear();
		}

	}

	private I0160Message readMessage(TextMessage message) throws JMSException {
		I0160Message i0160Message = null;
		String jmsCorrelationId = (message.getJMSCorrelationID() != null ? message.getJMSCorrelationID() : "");
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("JMSMessageID", message.getJMSMessageID());
			MDC.put("JMSCorrelationID", jmsCorrelationId);
			logger.info("Reading message from MQ.");
			i0160Message = (I0160Message) FileUtils.convertXmlStringToObject(message.getText(), I0160Message.class);
			logger.info("Message successfully read from MQ.");
		} catch (Exception e) {
			logger.info("Message unsuccessfully read from MQ.");
			logger.info(e.getMessage());
		}
		return i0160Message;
	}

	private List<ProductHierarchy> parseMessage(I0160Message i0160Message) {
		String messageId;
		List<ProductHierarchy> productHierarchyList = null;
		try {
			if (i0160Message.getHeader() != null) {
				messageId = i0160Message.getHeader().getMessageId();
				MDC.put("MessageID", messageId);
				logger.info("Parsing message");
			} else {
				logger.info("Parsing message No Message ID found");
			}
			productHierarchyList = i0160Parser.parse(i0160Message);
			logger.info("Successfully parsed record");
		} catch (Exception e) {
			logger.info("Unsuccessfully parsed record");
			logger.info(e.getMessage());
		}
		return productHierarchyList;
	}

}
