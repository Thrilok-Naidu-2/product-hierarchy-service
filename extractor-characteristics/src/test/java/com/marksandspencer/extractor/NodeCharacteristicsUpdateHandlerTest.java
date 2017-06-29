package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import org.junit.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


public class NodeCharacteristicsUpdateHandlerTest {

    @Test
    public void testHandlerIfProductHierarchyIsUpdatedInDb() throws Exception {
        final NodeCharacteristicsRepository nodeCharacteristicsRepository = mock(NodeCharacteristicsRepository.class);
        final NodeCharacteristicsUpdateHandler nodeCharacteristicsUpdateHandler = new NodeCharacteristicsUpdateHandler();
        nodeCharacteristicsUpdateHandler.setNodeCharacteristicsRepository(nodeCharacteristicsRepository);

        final NodeCharacteristics nodeCharacteristics = new NodeCharacteristics();
        nodeCharacteristicsUpdateHandler.processMessage(nodeCharacteristics);

        verify(nodeCharacteristicsRepository , times(1)).save(nodeCharacteristics);
    }

}
