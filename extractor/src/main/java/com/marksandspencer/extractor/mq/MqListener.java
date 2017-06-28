package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;


import javax.jms.JMSException;
import javax.jms.TextMessage;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;


@Component
public class MqListener {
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
		System.out.println("message from queue is :  " + message.getText());   //TODO - remove this - only here for debug purposes
		messageConsumer.accept(message.getText());

		final I0160Message i0160Message = (I0160Message) FileUtils.convertXmlStringToObject((String) message.getText(), I0160Message.class);

		final List<ProductHierarchy> productHierarchyList = i0160Parser.parse(i0160Message);

		// get a list of IDs. Doing this as the list.contains code will not work using List<ProductHierarchy> in the scenario where one of the parents has changed due to compared objects not being equal
		final List<String> productHierarchyIdList = productHierarchyList.stream().map(ph -> ph.getValue()).collect(Collectors.toList());

		System.out.println(" repo count is " + repository.count());

		repository.findAll().stream().map(ph -> ph.getValue()).filter(nodeValue -> !productHierarchyIdList.contains(nodeValue)).forEach(id -> productHierarchyUpdateHandler.deleteOldProductHierachy(id));

		productHierarchyList.forEach(productHierarchy -> productHierarchyUpdateHandler.processMessage(productHierarchy));


	}

	public void send(String queue, String message) {
		System.out.println("send");
		System.out.println("send - Message: {}" + message);

		jmsTemplate.convertAndSend(queue, message);
	}

}
