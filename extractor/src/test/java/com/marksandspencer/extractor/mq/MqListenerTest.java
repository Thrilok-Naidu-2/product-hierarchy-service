package com.marksandspencer.extractor.mq;

import com.marksandspencer.extractor.handler.MqMessageHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyDeletionHandler;
import com.marksandspencer.extractor.handler.ProductHierarchyUpdateHandler;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.StandAloneDataExtractStatusRepository;
import jakarta.jms.TextMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.function.Consumer;

import static java.nio.file.Files.readAllBytes;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MqListenerTest {

    //Test class to check deletion logic of producthierarchy extract

    @Mock
    private Consumer<String> messageConsumer;

    @Mock
    private I0160Parser i0160Parser;

    @Mock
    private ProductHierarchyDeletionHandler productHierarchyDeletionHandler;

    @Mock
    private ProductHierarchyUpdateHandler productHierarchyUpdateHandler;

    @Mock
    private MqMessageHandler mqMessageHandler;

    @Mock
    private StandAloneDataExtractStatusRepository standAloneDexHandler;

    @Mock
    private TextMessage textMessage;

    @Mock
    private Logger logger;

    private MqListener mqListener;

    private String sampleXml;


    @BeforeEach
    public void setup() throws IOException {
        MockitoAnnotations.openMocks(this);
        mqListener = new MqListener(messageConsumer, productHierarchyDeletionHandler,
                productHierarchyUpdateHandler, i0160Parser,
                mqMessageHandler, standAloneDexHandler, logger);
        doNothing().when(messageConsumer).accept(any());
        sampleXml = new String(readAllBytes(Paths.get("src/test/resources/sample-producthierarchy.xml")));
    }

    @Test
    public void toTestProductHierarchyDeletion() throws Exception {
        when(textMessage.getText()).thenReturn(sampleXml);
        when(mqMessageHandler.shouldProcessMessage(any())).thenReturn(true);
        when(i0160Parser.parse(any())).thenReturn(new ArrayList<>());
        when(standAloneDexHandler.deleteByExtractName("producthierarchy")).thenReturn(1L);
        mqListener.messageProcessing(textMessage, "traceMessage");
        verify(standAloneDexHandler, times(1)).deleteByExtractName("producthierarchy");
        verify(logger).info("Record with extractName 'producthierarchy' has been deleted from the collection.");
    }

    @Test
    public void testMessageProcessingIfRecordNoRecordFound() throws Exception {
        when(textMessage.getText()).thenReturn(sampleXml);
        when(mqMessageHandler.shouldProcessMessage(any())).thenReturn(true);
        when(i0160Parser.parse(any())).thenReturn(new ArrayList<>());
        when(standAloneDexHandler.deleteByExtractName("producthierarchy")).thenReturn(0L);
        mqListener.messageProcessing(textMessage, "traceMessage");
        verify(standAloneDexHandler, times(1)).deleteByExtractName("producthierarchy");
        verify(logger).info("No record with extractName 'producthierarchy' found in the collection.");
    }
    
}
