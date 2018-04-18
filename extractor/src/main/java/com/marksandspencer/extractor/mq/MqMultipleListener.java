package com.marksandspencer.extractor.mq;


import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import javax.jms.JMSException;
import javax.jms.TextMessage;

@Component
@Profile({"!prod", "!test"})
public class MqMultipleListener {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private final Tracer tracer = new Tracer(logger);

	@Autowired
	private MqListener mqListener;

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory1")
    public void receiveMessage(TextMessage message) throws JMSException {
		String traceMessage = "Processing MQ message.";
		System.out.println("Processing MQ message1.");
		mqListener.messageProcessing(message);
	}

	@JmsListener(destination = "${mq.queue}", containerFactory = "defaultJmsListenerContainerFactory2")
    public void receiveMessage1(TextMessage message)  throws JMSException {
		System.out.println("Processing MQ message.2");
		mqListener.messageProcessing(message);
	}



}
