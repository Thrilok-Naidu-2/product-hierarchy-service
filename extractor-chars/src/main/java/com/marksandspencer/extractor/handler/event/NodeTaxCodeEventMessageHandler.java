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

        NodeTaxCodeUpdateEvent nodeTaxCodeUpdateEvent = (NodeTaxCodeUpdateEvent) EventMessageUtils.getEventObjectFromJsonMessage(eventMessage, NodeTaxCodeUpdateEvent.class);
        List<NodeTaxCodeUpdateEvent.EventMessage> eventMessages = nodeTaxCodeUpdateEvent.getEventMessages();
        if (eventMessages == null || eventMessages.isEmpty()) {
            throw new EventMessageHandlerException("Node Tax code Update Event Messages are Empty. Unable to process further");
        }
        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate = eventMessages.stream().map(this::buildDefaultTaxCodes).collect(Collectors.toList());

        LookUp lookup = lookupRepository.findByTableId(DEFAULT_TAX_CODE_TABLE);

        List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb = (List<DefaultTaxCode.DefaultTaxCodeRecord>) lookup.getLookup().getRecords();

        List<DefaultTaxCode.DefaultTaxCodeRecord> filteredDefaultTaxCodeRecords = buildFilteredDefaultTaxCodes(defaultTaxCodeRecordsFromDb, defaultTaxCodeRecordsToUpdate);


        defaultTaxCodeService.save(filteredDefaultTaxCodeRecords);
    }

    private DefaultTaxCode.DefaultTaxCodeRecord buildDefaultTaxCodes(final NodeTaxCodeUpdateEvent.EventMessage eventMessage) {
        DefaultTaxCode.DefaultTaxCodeRecord defaultTaxCode = new DefaultTaxCode.DefaultTaxCodeRecord();
        defaultTaxCode.setNodeId(eventMessage.getNodeId());
        defaultTaxCode.setTaxCode(eventMessage.getTaxCode());
        return defaultTaxCode;
    }

    public List<DefaultTaxCode.DefaultTaxCodeRecord> buildFilteredDefaultTaxCodes(final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsFromDb, final List<DefaultTaxCode.DefaultTaxCodeRecord> defaultTaxCodeRecordsToUpdate) {

        List<String> nodeIds = defaultTaxCodeRecordsToUpdate.stream().map(defaultTaxCodeRecord -> defaultTaxCodeRecord.getNodeId())
                .collect(Collectors.toList());

        List<DefaultTaxCode.DefaultTaxCodeRecord> filteredDefaultTaxCodeRecords = defaultTaxCodeRecordsFromDb.stream().filter(defaultTaxCodeRecord -> (!nodeIds.contains(defaultTaxCodeRecord.getNodeId()))).collect(Collectors.toList());

        filteredDefaultTaxCodeRecords.addAll(defaultTaxCodeRecordsToUpdate);

        return filteredDefaultTaxCodeRecords;

    }




}
