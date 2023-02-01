package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.NodeCharacteristics;
import com.marksandspencer.extractor.factory.NodeCharacteristicsFactory;
import com.marksandspencer.extractor.handler.NodeCharacteristicsDeletionHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsHandler;
import com.marksandspencer.extractor.handler.NodeCharacteristicsUpdateHandler;
import com.marksandspencer.extractor.repository.NodeCharacteristicsDeleteRepository;
import com.marksandspencer.extractor.repository.NodeCharacteristicsRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class NodeCharacteristicsHandlerTest {
    private NodeCharacteristicsRepository repository = mock(NodeCharacteristicsRepository.class);

    private NodeCharacteristicsDeleteRepository nodeCharacteristicsDeleteRepository = mock(NodeCharacteristicsDeleteRepository.class);

    private static final String ID_1 = "ID_1";

    private static final String ID_2 = "ID_2";

    private static final String ID_3 = "ID_3";

    private static final String NODE_ID_ATTRIBUTE_GROUP = "FRD01";

    private static final String NODE_ID_ATTRIBUTE_GROUP_NAME = "X";

    private static final String NODE_ID_ATTRIBUTE_GROUP_VALUE = "A";



    @Test
    public void shouldSaveNodes() throws Exception {
        final NodeCharacteristicsUpdateHandler handler = new NodeCharacteristicsUpdateHandler();
        setHandlerRepository(handler);

        final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.buildNodeCharacteristics(ID_1);
        final List<NodeCharacteristics> nodeCharacteristicsList = new ArrayList<>(Arrays.asList(nodeCharacteristics));
        handler.processMessages(nodeCharacteristicsList);

        verify(repository , times(1)).save(nodeCharacteristics);
    }

    @Test
    public void shouldDeleteNodesNotInUpdatedMessage() throws Exception {
        final NodeCharacteristicsDeletionHandler handler = new NodeCharacteristicsDeletionHandler();
        setHandlerRepository(handler);

        final List<NodeCharacteristics> nodeCharacteristicsList = buildNodeCharacteristicsListByIds(new String[]{ID_1});
        when(repository.findAll()).thenReturn(nodeCharacteristicsList);

        final List<NodeCharacteristics> nodeCharacteristicsUpdateList = buildNodeCharacteristicsListByIds(new String[]{ID_2});
        handler.processMessages(nodeCharacteristicsUpdateList);
        verify(repository, times(1)).deleteById(ID_1);
    }

    @Test
    public void shouldSaveNodeCharacteristicsAttributes() throws Exception {
        final NodeCharacteristicsUpdateHandler handler = new NodeCharacteristicsUpdateHandler();
        setHandlerRepository(handler);

        final NodeCharacteristics nodeCharacteristics = NodeCharacteristicsFactory.buildNodeCharacteristicsfromNode(ID_3, NODE_ID_ATTRIBUTE_GROUP, NODE_ID_ATTRIBUTE_GROUP_NAME, NODE_ID_ATTRIBUTE_GROUP_VALUE);
        final List<NodeCharacteristics> nodeCharacteristicsList = Arrays.asList(nodeCharacteristics);
        handler.processMessages(nodeCharacteristicsList);

        verify(repository , times(1)).save(nodeCharacteristics);

    }

    private List<NodeCharacteristics> buildNodeCharacteristicsListByIds(final String[] ids) {
        return Arrays.stream(ids).map(id -> NodeCharacteristicsFactory.buildNodeCharacteristics(id)).collect(Collectors.toList());
    }

    private void setHandlerRepository(final NodeCharacteristicsHandler handler) {
        handler.setRepository(repository);
        handler.setNodeCharacteristicsDeleteRepository(nodeCharacteristicsDeleteRepository);
    }

}
