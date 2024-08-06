package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.NodeCountByLevelInfo;
import com.marksandspencer.extractor.domain.persistence.ProductHierDelete;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchyChars;
import com.marksandspencer.extractor.kafka.ksql.ProductHierarchyCharsFullDocKsqlRepo;
import com.marksandspencer.extractor.kafka.ksql.ProductHierarchyFullDocEventPullQuery;
import com.marksandspencer.extractor.repository.ProductHierarchyCharsDeleteRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyCharsRepository;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.MdInterfaceItemComparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Qualifier("ProducthierarchyDataIntegrityProcessor")
public class ProducthierarchyDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    ProductHierarchyRepository productHierarchyRepository;

    @Autowired
    ProductHierarchyCharsRepository productHierarchyCharsRepository;

    @Autowired
    ProductHierarchyFullDocEventPullQuery productHierarchyFullDocEventPullQuery;

    @Autowired
    ProductHierarchyCharsFullDocKsqlRepo productHierarchyCharsFullDocKsqlRepo;

    @Autowired
    ProductHierarchyCharsDeleteRepository productHierarchyCharsDeleteRepository;

    @Value("${product.dataintegrity.shouldEnableEventStreamRecon:false}")
    private boolean shouldEnableEventStreamRecon;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public ProducthierarchyDataIntegrityProcessor(final ProductHierarchyRepository productHierarchyRepository) {
        this.productHierarchyRepository = productHierarchyRepository;
    }

    /**
     * For ProductHierarchy Interface, Idocs list and Article list has been fetched from Mongo and compared with I0882 data.
     */
    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

        dataIntegrityResult.setiDocInMongo(getIDocInMongo());
        dataIntegrityResult.setiDocInSap(getIDocInSap(mdInterface));

        dataIntegrityResult.setNodeCountByLevelInMongo(new ArrayList<>());
        dataIntegrityResult.setNodeCountByLevelInSap(new ArrayList<>());
        dataIntegrityResult.setAdditionalNodeCountByLevelInMongo(new ArrayList<>());
        dataIntegrityResult.setAdditionalNodeCountByLevelInSap(new ArrayList<>());
        Map<String, List<String>> productHierarchyFullDocEventQueryResult = new HashMap<>();
        List<String> productHierarchyDeleteEventSent = new ArrayList<>();
        List<String> productHierarchyCharsFullDocEventQueryResult = new ArrayList<>();
        List<String> productHierarchyCharsFullDocDeleteEventQueryResult = new ArrayList<>();

        if (shouldEnableEventStreamRecon) {
            dataIntegrityResult.setMissingProductHierarchyEventsCountByLevel(new ArrayList<>());
            productHierarchyFullDocEventQueryResult = productHierarchyFullDocEventPullQuery.getProductHierarchyFullDocEvents(startTime.toEpochMilli(), endTime.toEpochMilli());
            productHierarchyDeleteEventSent = productHierarchyFullDocEventPullQuery.getDelProductHierarchyFullDocEvents(startTime.toEpochMilli(), endTime.toEpochMilli());
            dataIntegrityResult.setDeletedProductHierarchyEventSent(productHierarchyDeleteEventSent);

            dataIntegrityResult.setMissingProductHierarchyCharsEventsByHierNode(new ArrayList<>());
            dataIntegrityResult.setMissingProductHierarchyCharsDeleteEventsByHierNode(new ArrayList<>());
            productHierarchyCharsFullDocEventQueryResult = productHierarchyCharsFullDocKsqlRepo.getProductHierarchyCharsFullDocEvents(startTime.toEpochMilli(), endTime.toEpochMilli());
            logger.debug("IdsFromStreams : " + productHierarchyCharsFullDocEventQueryResult);
            List<ProductHierarchyChars> hierNodeListFromMongo = productHierarchyCharsRepository.findNodeIdByLastUpdatedBetween(startTime, endTime);
            List<String> hierNodeIdListFromMongo = hierNodeListFromMongo.stream().map(x -> x.getNodeId()).distinct().collect(Collectors.toList());
            logger.debug("hierNodeListFromMongo : " + hierNodeIdListFromMongo);
            List<String> missingProductHierarchyCharsEvents = new ArrayList<>();
            hierNodeIdListFromMongo.removeAll(productHierarchyCharsFullDocEventQueryResult);
            missingProductHierarchyCharsEvents = hierNodeIdListFromMongo;
            logger.debug("Missing Chars Event Ids : " + missingProductHierarchyCharsEvents);
            dataIntegrityResult.setMissingProductHierarchyCharsEventsByHierNode(missingProductHierarchyCharsEvents);

            productHierarchyCharsFullDocDeleteEventQueryResult = productHierarchyCharsFullDocKsqlRepo.getDelProductHierarchyCharsFullDocEvents(startTime.toEpochMilli(), endTime.toEpochMilli());
            logger.debug("DeleteIdsFromStreams : " + productHierarchyCharsFullDocDeleteEventQueryResult);
            List<ProductHierDelete> hierNodeDeleteListFromMongo = productHierarchyCharsDeleteRepository.findNodeIdByLastUpdatedBetween(startTime, endTime);
            List<String> nodeIdsFromMongo = hierNodeDeleteListFromMongo.stream().flatMap(item -> item.getNodeID().stream()).collect(Collectors.toList());
            logger.debug("DeleteFromMongoNodeIds : " + nodeIdsFromMongo);
            List<String> missingProductHierarchyCharsDelEvents = new ArrayList<>();
            nodeIdsFromMongo.removeAll(productHierarchyCharsFullDocDeleteEventQueryResult);
            missingProductHierarchyCharsDelEvents = nodeIdsFromMongo;
            logger.debug("Missing DeleteChars Event Ids : " + missingProductHierarchyCharsDelEvents);
            dataIntegrityResult.setMissingProductHierarchyCharsDeleteEventsByHierNode(missingProductHierarchyCharsDelEvents);
            productHierarchyCharsDeleteRepository.deleteAll();
        }



        final List<I0882Message.MdArthierStats> articlehierStatusList = mdInterface.getMdArthierStatsList();

        for (I0882Message.MdArthierStats mdArthierStats : articlehierStatusList) {
            reconcileArticleHierarchyByLevel(mdArthierStats, dataIntegrityResult, productHierarchyFullDocEventQueryResult);
        }

        return dataIntegrityResult;
    }

    private void reconcileArticleHierarchyByLevel(final I0882Message.MdArthierStats mdArthierStats, final DataIntegrityResult dataIntegrityResult, Map<String, List<String>> productHierarchyFullDocEventQueryResult) {

        long nodeCountInMongo = productHierarchyRepository.countByLevel(mdArthierStats.getHierarchyLevel());
        long nodeCountInSap = DataReconciliationHelper.getLongForString(mdArthierStats.getNodeCount());

        long additionalNodeCountInMongo = 0L;
        long additionalNodeCountInSap = 0L;

        String level = mdArthierStats.getHierarchyLevel();

        if (nodeCountInMongo > nodeCountInSap) {
            additionalNodeCountInMongo = nodeCountInMongo - nodeCountInSap;
            if (additionalNodeCountInMongo > 0) {
                logger.warn("Additional Node Count of " + additionalNodeCountInMongo + " has been found at level " + level + " in Mongo");
            }
        } else {
            additionalNodeCountInSap = nodeCountInSap - nodeCountInMongo;
            if (additionalNodeCountInSap > 0) {
                logger.warn("Additional Node Count of " + additionalNodeCountInSap + " has been found at level " + level + " in Sap");
            }
        }


        if (shouldEnableEventStreamRecon) {
            if (productHierarchyFullDocEventQueryResult != null) {
                long nodeCountInEvent = productHierarchyFullDocEventQueryResult.get(mdArthierStats.getHierarchyLevel()) != null ? productHierarchyFullDocEventQueryResult.get(mdArthierStats.getHierarchyLevel()).size() : 0L;
                long missingNodeCountInEvent = 0L;
                if (nodeCountInEvent < nodeCountInSap) {
                    missingNodeCountInEvent = nodeCountInSap - nodeCountInEvent;
                    if (missingNodeCountInEvent > 0) {
                        logger.warn("Missing Node Count of " + missingNodeCountInEvent + " has been found at level " + level + " in public events");
                    }
                }
                dataIntegrityResult.getMissingProductHierarchyEventsCountByLevel().add(createNodeCountByLevelInfo(level, missingNodeCountInEvent));
            }
        }

        dataIntegrityResult.getNodeCountByLevelInMongo().add(createNodeCountByLevelInfo(level, nodeCountInMongo));
        dataIntegrityResult.getNodeCountByLevelInSap().add(createNodeCountByLevelInfo(level, nodeCountInSap));
        dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().add(createNodeCountByLevelInfo(level, additionalNodeCountInMongo));
        dataIntegrityResult.getAdditionalNodeCountByLevelInSap().add(createNodeCountByLevelInfo(level, additionalNodeCountInSap));
    }

    private NodeCountByLevelInfo createNodeCountByLevelInfo(String level, long count) {
        NodeCountByLevelInfo nodeCountByLevelInfo = new NodeCountByLevelInfo();
        nodeCountByLevelInfo.setNodeCount(count);
        nodeCountByLevelInfo.setNodeLevel(level);
        return nodeCountByLevelInfo;
    }

    private String getIDocInMongo() {
        String iDocInMongo = null;
        ProductHierarchy productHierarchyNode = productHierarchyRepository.findTopByOrderByLastUpdated();
        if (productHierarchyNode != null) {
            iDocInMongo = productHierarchyNode.getSourceTransactionId();
        }
        return iDocInMongo;
    }

    private String getIDocInSap(final I0882Message.MdInterface mdInterface) {
        Collections.sort(mdInterface.getMdInterfaceItems(), new MdInterfaceItemComparator());
        return mdInterface.getMdInterfaceItems().get(mdInterface.getMdInterfaceItems().size() - 1).getiDocNum();
    }


}
