package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.MqMessageHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyDeletionHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.helper.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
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

	private final Consumer<String> messageConsumer;

	private final I0160Parser i0160Parser;

	private final ProductHierarchyDeletionHandler productHierarchyDeletionHandler;

	private final ProductHierarchyUpdateHandler productHierarchyUpdateHandler;

	private final MqMessageHandler mqMessageHandler;

	@Autowired
	public MqListener(
			Consumer<String> messageConsumer,
			ProductHierarchyDeletionHandler productHierarchyDeletionHandler,
			ProductHierarchyUpdateHandler productHierarchyUpdateHandler,
			I0160Parser i0160Parser,
			MqMessageHandler mqMessageHandler) {
		this.messageConsumer = messageConsumer;
		this.productHierarchyDeletionHandler = productHierarchyDeletionHandler;
		this.productHierarchyUpdateHandler = productHierarchyUpdateHandler;
		this.i0160Parser = i0160Parser;
		this.mqMessageHandler = mqMessageHandler;
	}

	public void messageProcessing(TextMessage message, String traceMessage)  throws JMSException {
        try {
            initMdc(message);
            tracer.start(traceMessage);

			messageConsumer.accept(message.getText()); //TODO: this is really used only for tests. Would be good to refactor not mixing with production code (if possible)
            I0160Message i0160Message = unmarshall(message);

            if (mqMessageHandler.shouldProcessMessage(i0160Message)) {
				List<ProductHierarchy> productHierarchyList = parse(i0160Message);

				productHierarchyDeletionHandler.processNodes(productHierarchyList);
				productHierarchyUpdateHandler.processNodes(productHierarchyList);
			} else {
				logger.debug("Message is not most recent. Ignoring");
			}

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
		String iDocNum = null;
		String createdtimeStamp = null;
		if (i0160Message != null && i0160Message.getHeader() != null) {
			messageId = i0160Message.getHeader().getMessageId();
		}
		if (i0160Message != null && i0160Message.getHeader() != null) {
			messageId = i0160Message.getHeader().getMessageId();
			createdtimeStamp = i0160Message.getHeader().getCreatedAt();
			if (i0160Message.getHeader().getIntegrationExtension() != null) {
				iDocNum = i0160Message.getHeader().getIntegrationExtension().getiDocNum();
			}
		}

		setMdc("MessageID", messageId);
		setMdc("IDocNum", iDocNum);
		setMdc("CreatedTimestamp", createdtimeStamp);
		if (messageId == null) {
			logger.warn("Could not retrieve MessageID from SAP message.");
		}
	}

	private List<ProductHierarchy> parse(I0160Message i0160Message) {
		String traceMessage = "Parsing SAP message.";

		try {
			tracer.start(traceMessage);

			List<ProductHierarchy> productHierarchyList = i0160Parser.parse(i0160Message);

			tracer.end(traceMessage);
			return productHierarchyList;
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
