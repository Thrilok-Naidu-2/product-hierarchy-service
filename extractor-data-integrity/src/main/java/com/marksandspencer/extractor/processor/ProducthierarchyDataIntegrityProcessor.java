package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.NodeCountByLevelInfo;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import com.marksandspencer.helper.product.MdInterfaceItemComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
@Qualifier("ProducthierarchyDataIntegrityProcessor")
public class ProducthierarchyDataIntegrityProcessor implements DataIntegrityProcessor {

	@Autowired
	ProductHierarchyRepository productHierarchyRepository;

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

		final List<I0882Message.MdArthierStats> articlehierStatusList = mdInterface.getMdArthierStatsList();

		for (I0882Message.MdArthierStats mdArthierStats : articlehierStatusList) {
			reconcileArticleHierarchyByLevel(mdArthierStats, dataIntegrityResult);
		}

		return dataIntegrityResult;
	}

	private void reconcileArticleHierarchyByLevel(final I0882Message.MdArthierStats mdArthierStats, final DataIntegrityResult dataIntegrityResult) {

		long nodeCountInMongo = productHierarchyRepository.countByLevel(mdArthierStats.getHierarchyLevel());
		long nodeCountInSap = DataReconciliationHelper.getLongForString(mdArthierStats.getNodeCount());

		long additionalNodeCountInMongo = 0L;
		long additionalNodeCountInSap = 0L;

		if (nodeCountInMongo > nodeCountInSap) {
			additionalNodeCountInMongo = nodeCountInMongo - nodeCountInSap;
		} else {
			additionalNodeCountInSap = nodeCountInSap - nodeCountInMongo;
		}

		String level = mdArthierStats.getHierarchyLevel();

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
