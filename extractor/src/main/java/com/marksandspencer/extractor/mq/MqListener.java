package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.handler.MqMessageHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyDeletionHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.logging.Tracer;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.StandAloneDataExtractStatusRepository;
import com.marksandspencer.helper.FileUtils;
import jakarta.jms.JMSException;
import jakarta.jms.TextMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@Component
public class MqListener {

    @Autowired
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    private Tracer tracer = new Tracer(logger);

    private final Consumer<String> messageConsumer;

    private final I0160Parser i0160Parser;

    private final ProductHierarchyDeletionHandler productHierarchyDeletionHandler;

    private final ProductHierarchyUpdateHandler productHierarchyUpdateHandler;

    private final MqMessageHandler mqMessageHandler;

    private final StandAloneDataExtractStatusRepository standAloneDexHandler;

    @Autowired
    public MqListener(Consumer<String> messageConsumer,
                      ProductHierarchyDeletionHandler productHierarchyDeletionHandler,
                      ProductHierarchyUpdateHandler productHierarchyUpdateHandler,
                      I0160Parser i0160Parser,
                      MqMessageHandler mqMessageHandler,
                      StandAloneDataExtractStatusRepository standAloneDexHandler,
                      Logger logger) {
        this.messageConsumer = messageConsumer;
        this.productHierarchyDeletionHandler = productHierarchyDeletionHandler;
        this.productHierarchyUpdateHandler = productHierarchyUpdateHandler;
        this.i0160Parser = i0160Parser;
        this.mqMessageHandler = mqMessageHandler;
        this.standAloneDexHandler = standAloneDexHandler;
        this.logger = logger;
    }


    public void messageProcessing(TextMessage message, String traceMessage) throws Exception {
        try {
            initMdc(message);
            tracer.start(traceMessage);

            messageConsumer.accept(message.getText());
            I0160Message i0160Message = unmarshall(message);

            if (mqMessageHandler.shouldProcessMessage(i0160Message)) {
                List<ProductHierarchy> productHierarchyList = parse(i0160Message);

                productHierarchyDeletionHandler.processNodes(productHierarchyList);
                productHierarchyUpdateHandler.processNodes(productHierarchyList);
            } else {
                logger.debug("Message is not most recent. Ignoring");
            }
            tracer.end(traceMessage);
            clearDataExtractStatus();
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
        } finally {
            clearMdc();
        }
    }

    private void clearDataExtractStatus() {
        try {
            long deletedCount = standAloneDexHandler.deleteByExtractName("producthierarchy");
            if (deletedCount > 0) {
                logger.info("Record with extractName 'producthierarchy' has been deleted from the collection.");
            } else {
                logger.info("No record with extractName 'producthierarchy' found in the collection.");
            }
        } catch (Exception e) {
            logger.error("Failed to delete record with extractName 'producthierarchy' from MongoDB.", e);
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
            createdtimeStamp = i0160Message.getHeader().getCreatedAt();
            if (i0160Message != null && i0160Message.getHeader().getIntegrationExtension() != null) {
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

    private void setMdc(String key, String value) {
        MDC.put(key, value != null ? value : "");
    }

    private void clearMdc() {
        MDC.clear();
    }
}
