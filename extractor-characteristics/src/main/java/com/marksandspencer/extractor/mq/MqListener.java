package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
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

	private NodeCharacteristicsRepository repository;

	private I0160Parser i0160Parser;

	@Autowired
	private NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler;

	public MqListener(@Autowired JmsTemplate jmsTemplate, @Autowired Consumer<String> messageConsumer, @Autowired NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler, @Autowired NodeCharacteristicsRepository nodeCharacteristicsRepository, I0160Parser i0160Parser) {
		this.jmsTemplate = jmsTemplate;
		this.messageConsumer = messageConsumer;
		this.nodeCharacteristicsUpdateHandler = nodeCharacteristicsUpdateHandler;
		this.repository = nodeCharacteristicsRepository;
		this.i0160Parser = i0160Parser;
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws JMSException {
		messageConsumer.accept(message.getText());

		final I0160Message i0160Message = (I0160Message) FileUtils.convertXmlStringToObject(message.getText(), I0160Message.class);
		final List<NodeCharacteristics> nodeCharacteristicsList = i0160Parser.parse(i0160Message);

		final List<String> nodeCharacteristicsIds = nodeCharacteristicsList.stream().map(nodeCharacteristics -> nodeCharacteristics.getId()).collect(Collectors.toList());

		repository.findAll().stream().map(nodeCharacteristics -> nodeCharacteristics.getId()).filter(id -> !nodeCharacteristicsIds.contains(id)).forEach(id -> nodeCharacteristicsUpdateHandler.deleteById(id));

		nodeCharacteristicsList.forEach(nodeCharacteristics -> nodeCharacteristicsUpdateHandler.processMessage(nodeCharacteristics));

	}

}
