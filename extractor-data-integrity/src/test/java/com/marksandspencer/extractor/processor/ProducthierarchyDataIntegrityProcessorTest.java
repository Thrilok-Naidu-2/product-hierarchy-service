package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.NodeCountByLevelInfo;
import com.marksandspencer.extractor.repository.ProductHierarchyRepository;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.helper.product.DataReconciliationHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProducthierarchyDataIntegrityProcessorTest {

    private static final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);

    private static I0882Message productHierarchyMessage;

    private ProducthierarchyDataIntegrityProcessor producthierarchyDataIntegrityProcessor = new ProducthierarchyDataIntegrityProcessor(productHierarchyRepository);

    private static I0882Message.MdInterface mdInterface;

    private static final Instant startTime = DataReconciliationHelper.getInstantForDateTime("04.07.2018 00:00:00", "dd.MM.yyyy HH:mm:ss");

    private static final Instant endTime = DataReconciliationHelper.getInstantForDateTime("04.07.2018 01:00:00", "dd.MM.yyyy HH:mm:ss");

    private static final String LEVEL_01 = "01";

    private static final String LEVEL_02 = "02";

    private static final String LEVEL_03 = "03";

    private static final String LEVEL_04 = "04";

    private static final String LEVEL_05 = "05";

    private static final String LEVEL_06 = "06";

    private static final String LEVEL_07 = "07";

    private static final String LEVEL_08 = "08";

    @BeforeAll
    public static void setUp() {
        productHierarchyMessage = I0882MessageCreator.createBareMinimumI0882Message();
        mdInterface = I0882MessageCreator.getMdInterface(productHierarchyMessage, 0);

        when(productHierarchyRepository.countByLevel(LEVEL_01)).thenReturn(1L);
        when(productHierarchyRepository.countByLevel(LEVEL_02)).thenReturn(2L);
        when(productHierarchyRepository.countByLevel(LEVEL_03)).thenReturn(4L);
        when(productHierarchyRepository.countByLevel(LEVEL_04)).thenReturn(8L);
        when(productHierarchyRepository.countByLevel(LEVEL_05)).thenReturn(16L);
        when(productHierarchyRepository.countByLevel(LEVEL_06)).thenReturn(32L);
        when(productHierarchyRepository.countByLevel(LEVEL_07)).thenReturn(64L);
        when(productHierarchyRepository.countByLevel(LEVEL_08)).thenReturn(128L);
    }

    @Test
    public void testGetDataIntegrityResult() throws Exception {

        DataIntegrityResult dataIntegrityResult = producthierarchyDataIntegrityProcessor.getDataIntegrityResult(mdInterface, startTime, endTime);

        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_01, 1L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_02, 2L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_03, 21L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_04, 80L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_05, 179L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_06, 729L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_07, 2277L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_08, 8802L)));

        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_01, 1L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_02, 2L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_03, 4L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_04, 8L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_05, 16L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_06, 32L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_07, 64L)));
        assertTrue(dataIntegrityResult.getNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_08, 128L)));

        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_01, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_02, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_03, 17L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_04, 72L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_05, 163L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_06, 697L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_07, 2213L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInSap().contains(new NodeCountByLevelInfo(LEVEL_08, 8674L)));

        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_01, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_02, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_03, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_04, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_05, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_06, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_07, 0L)));
        assertTrue(dataIntegrityResult.getAdditionalNodeCountByLevelInMongo().contains(new NodeCountByLevelInfo(LEVEL_08, 0L)));
    }
}