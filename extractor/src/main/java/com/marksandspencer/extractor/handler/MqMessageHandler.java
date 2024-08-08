package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.extractor.repository.StandAloneDataExtractStatusRepository;
import com.marksandspencer.utils.datetime.InstantUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MqMessageHandler {

    private final ProductHierarchyRepository repository;

    private final StandAloneDataExtractStatusRepository standAloneDataExtractStatusRepository;

    @Autowired
    public MqMessageHandler(ProductHierarchyRepository repository, StandAloneDataExtractStatusRepository standAloneDataExtractStatusRepository) {
        this.repository = repository;
        this.standAloneDataExtractStatusRepository = standAloneDataExtractStatusRepository;
    }

    public boolean shouldProcessMessage(I0160Message i0160Message) {
        ProductHierarchy productHierarchy = repository.findTopByOrderByLastUpdated();
        return productHierarchy == null || productHierarchyRecordIsOlderOrSameAsMessage(productHierarchy, i0160Message);
    }

    private boolean productHierarchyRecordIsOlderOrSameAsMessage(final ProductHierarchy productHierarchy, final I0160Message message) {
        // if message later than productHierarchyRecord, result will be greater than 0
        return ! productHierarchy.getLastUpdatedSource().isAfter(InstantUtils.fromIsoDateTime(message.getHeader().getCreatedAt()));
    }
}