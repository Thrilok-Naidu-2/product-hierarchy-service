package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.NodeTaxCodeUpdateEvent;
import com.marksandspencer.extractor.exception.EventMessageHandlerException;
import com.marksandspencer.utils.middleware.domain.DefaultTaxCode;
import com.marksandspencer.utils.middleware.domain.LookUp;
import com.marksandspencer.utils.middleware.repository.LookupRepository;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Collections.emptyList;

@Component
public class NodeTaxCodeEventMessageHandler implements MessageHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final DefaultTaxCodeService defaultTaxCodeService;

    private final LookupRepository lookupRepository;

    private static final String DEFAULT_TAX_CODE_TABLE = "Default_Tax_Code";


    @Autowired
    public NodeTaxCodeEventMessageHandler(final DefaultTaxCodeService defaultTaxCodeService, final LookupRepository lookupRepository) {
        this.defaultTaxCodeService = defaultTaxCodeService;
        this.lookupRepository = lookupRepository;
    }

    public void processMessage(final String eventMessage) throws IOException {

        final NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = (NodeTaxCodeUpdateEvent) EventMessageUtils.getEventObjectFromJsonMessage(eventMessage, NodeTaxCodeUpdateEvent.class);
        final List<NodeTaxCodeUpdateEvent.EventMessage> eventMessages = nodeTaxCodeUpdateEvent.getEventMessages();

        eventMessages.stream().forEach(eventMessage1 -> eventMessage1.setTimeStamp(nodeTaxCodeUpdateEvent.getEventTime()));

        if (eventMessages == null || eventMessages.isEmpty()) {
            throw new EventMessageHandlerException("Node Tax code Update Event Messages are Empty. Unable to process further");
        }

        logger.info("The Event messages to be processed for update: " + eventMessage.toString());

        final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate = eventMessages.stream().map(this::buildDefaultTaxCodes).collect(Collectors.toList());
        final LookUp lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);

        final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb = lookup != null ? (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords() : emptyList();

        final List<DefaultTaxCode.DefaultTaxCodeRecord> filteredDefaultTaxCodeRecordsToUpdate = buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsFromDb, defaultTaxCodeRecordsToUpdate);

        defaultTaxCodeService.save(filteredDefaultTaxCodeRecordsToUpdate);

        logger.info("Tax Code records are processed and saved successfully");
    }

    private DefaultTaxCode.DefaultTaxCodeRecord buildDefaultTaxCodes(final NodeTaxCodeUpdateEvent.EventMessage eventMessage) {
        final DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCode = new DefaultTaxCode.DefaultTaxCodeRecord();
        defaultTaxCode.setNodeId(eventMessage.getNodeId());
        defaultTaxCode.setTaxCode(eventMessage.getTaxCode());
        defaultTaxCode.setTimeStamp(eventMessage.getTimeStamp());
        return defaultTaxCode;
    }

    protected List<DefaultTaxCode.DefaultTaxCodeRecord> buildFilteredDefaultTaxCodes(final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb, final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate) {


        final List<DefaultTaxCode.DefaultTaxCodeRecord> filteredDefaultTaxCodeRecordsToUpdate = filterDefaultTaxCodeRecordsToUpdate(defaultTaxCodeRecordsFromDb, defaultTaxCodeRecordsToUpdate);

        final List<String> nodeIds = filteredDefaultTaxCodeRecordsToUpdate.stream().map(defaultTaxCodeRecord -> defaultTaxCodeRecord.getNodeId()).collect(Collectors.toList());

        final List<DefaultTaxCode.DefaultTaxCodeRecord> filteredDefaultTaxCodeRecords = defaultTaxCodeRecordsFromDb.stream().filter(defaultTaxCodeRecord -> (!nodeIds.contains(defaultTaxCodeRecord.getNodeId()))).collect(Collectors.toList());

        filteredDefaultTaxCodeRecords.addAll(filteredDefaultTaxCodeRecordsToUpdate);

        return filteredDefaultTaxCodeRecords;

    }


    private List<DefaultTaxCode.DefaultTaxCodeRecord> filterDefaultTaxCodeRecordsToUpdate(final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb, final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate) {

        return defaultTaxCodeRecordsToUpdate.stream().filter(defaultTaxCodeRecordToUpdate -> !isRecentDefaultTaxCode(getDefaultTaxCodeRecordByNodeId(defaultTaxCodeRecordsFromDb, defaultTaxCodeRecordToUpdate.getNodeId()), defaultTaxCodeRecordToUpdate)).collect(Collectors.toList());
    }

    private DefaultTaxCode.DefaultTaxCodeRecord getDefaultTaxCodeRecordByNodeId(final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb, final String nodeId) {

        return defaultTaxCodeRecordsFromDb.stream().filter(defaultTaxCodeRecordFromDb -> defaultTaxCodeRecordFromDb.getNodeId().equals(nodeId)).findFirst().orElse(null);
    }

    private boolean isRecentDefaultTaxCode(DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCodeRecordsFromDb, DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCodeRecordsToUpdate) {
        if (defaultTaxCodeRecordsFromDb == null) {
            return false;
        } else if (defaultTaxCodeRecordsFromDb != null && defaultTaxCodeRecordsFromDb.getTimeStamp() != null && defaultTaxCodeRecordsToUpdate.getTimeStamp().isAfter(defaultTaxCodeRecordsFromDb.getTimeStamp())) {
            return false;
        } else if (defaultTaxCodeRecordsFromDb != null && defaultTaxCodeRecordsFromDb.getTimeStamp() != null && defaultTaxCodeRecordsToUpdate.getTimeStamp().isBefore(defaultTaxCodeRecordsFromDb.getTimeStamp())) {
            return true;
        } else {
            return false;
        }
    }
}






















