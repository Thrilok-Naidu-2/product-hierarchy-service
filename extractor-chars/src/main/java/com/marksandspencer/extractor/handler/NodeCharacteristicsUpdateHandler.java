package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.logging.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@EnableMongoAuditing
public class NodeCharacteristicsUpdateHandler extends NodeCharacteristicsHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final Tracer tracer = new Tracer(logger);

    public void processMessages(final List<NodeCharacteristics> nodeCharacteristicsList) {
        logger.info("Number of nodes to save: " + nodeCharacteristicsList.size());
        String traceMessage = "Saving characteristics nodes.";

        try {
            tracer.start(traceMessage);

            nodeCharacteristicsList.forEach(this::save);

            tracer.end(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }

    }

    private void save(NodeCharacteristics nodeCharacteristics) {
        String traceMessage = "Saving characteristics node: " + nodeCharacteristics.getNodeID();

        try {
            tracer.debugStart(traceMessage);

            repository.save(nodeCharacteristics);

            tracer.debugEnd(traceMessage);
        } catch (Exception exception) {
            tracer.failed(traceMessage, exception);
            throw exception;
        }
    }

}

