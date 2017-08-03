package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.handler.NodeCharacteristicsDeletionHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import com.marksandspencer.helper.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.TextMessage;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Component
public class MqListener {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	private JmsTemplate jmsTemplate;

	private Consumer<String> messageConsumer;

	private NodeCharacteristicsRepository repository;

	private I0160Parser i0160Parser;

	@Autowired
	private NodeCharacteristicsDeletionHandler nodeCharacteristicsDeletionHandler;

	@Autowired
	private NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler;

	public MqListener(@Autowired JmsTemplate jmsTemplate, @Autowired Consumer<String> messageConsumer, @Autowired NodeCharacteristicsDeletionHandler nodeCharacteristicsDeletionHandler,
					  @Autowired NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler, @Autowired NodeCharacteristicsRepository nodeCharacteristicsRepository, I0160Parser i0160Parser) {
		this.jmsTemplate = jmsTemplate;
		this.messageConsumer = messageConsumer;
		this.nodeCharacteristicsDeletionHandler = nodeCharacteristicsDeletionHandler;
		this.nodeCharacteristicsUpdateHandler = nodeCharacteristicsUpdateHandler;
		this.repository = nodeCharacteristicsRepository;
		this.i0160Parser = i0160Parser;
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory")
	public void receiveMessage(TextMessage message) throws JMSException {
		String traceMessage = "Processing MQ message.";

		try {
			initMdc(message);
			tracer.start(traceMessage);

			messageConsumer.accept(message.getText()); //TODO: this is really used only for tests. Would be good to refactor not mixing with production code (if possible)

			I0160Message i0160Message = unmarshall(message);

			List<NodeCharacteristics> nodeCharacteristicsList = parse(i0160Message);

			nodeCharacteristicsDeletionHandler.processMessages(nodeCharacteristicsList);
			nodeCharacteristicsUpdateHandler.processMessages(nodeCharacteristicsList);

			tracer.end(traceMessage);
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		} finally {
			clearMdc();
		}
	}

	private void initMdc(TextMessage message) throws JMSException {
		setTransactionMdc();
		setMqMessageMdc(message);
	}

	private void setTransactionMdc() throws JMSException {
		setMdc("transactionId", UUID.randomUUID().toString());
	}

	private void setMqMessageMdc(TextMessage message) throws JMSException {
		setMdc("JMSMessageID", message.getJMSMessageID());
		setMdc("JMSCorrelationID", message.getJMSCorrelationID());
	}

	private I0160Message unmarshall(TextMessage message) throws JMSException {
		String traceMessage = "Unmarshalling MQ message.";

		try {
			tracer.start(traceMessage);

			I0160Message i0160Message =  (I0160Message) FileUtils.convertXmlStringToObject(message.getText(), I0160Message.class);

			setSapMessageMdc(i0160Message);

			tracer.end(traceMessage);
			return i0160Message;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	private void setSapMessageMdc(I0160Message i0160Message) {
		String messageId = null;
		if (i0160Message != null && i0160Message.getHeader() != null) {
			messageId = i0160Message.getHeader().getMessageId();
		}

		setMdc("MessageID", messageId);

		if (messageId == null) {
			logger.warn("Could not retrieve MessageID from SAP message.");
		}
	}

	private List<NodeCharacteristics> parse(I0160Message i0160Message) {
		String traceMessage = "Parsing SAP message.";

		try {
			tracer.start(traceMessage);

			List<NodeCharacteristics> nodeCharacteristicsList = i0160Parser.parse(i0160Message);

			tracer.end(traceMessage);
			return nodeCharacteristicsList;
		} catch (Exception exception) {
			tracer.failed(traceMessage, exception);
			throw exception;
		}
	}

	/**
	 * When null value is put in MDC it does not appear in the log by default.
	 * This method ensures that it appears with empty value to express the intent that we wanted to add the value but could not retrieve it.
	 */
	private void setMdc(String key, String value) {
		MDC.put(key, value != null ? value : "");
	}

	private void clearMdc() {
		MDC.clear();
	}

}
