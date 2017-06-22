package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.configuration.ProductHierarchyConfig;
import com.marksandspencer.dataextract.domain.ProductHierarchyNode;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class ExtractTimeUtilsTest {

    private static final int EXTRACT_INTERVAL = 5;

    public static final int TIME_TO_CREATE_SEC = 75;

    @Mock
    private ProductHierarchyConfig productHierarchyConfig;

    @InjectMocks
    private ExtractTimeUtils extractTimeUtils;

    @Before
    public void setup() {
        setField(extractTimeUtils, "extractInterval", EXTRACT_INTERVAL);
    }

    @Test
    public void getExpectedTime() {
        when(productHierarchyConfig.getEstimatedTimeToCreateInSec()).thenReturn(TIME_TO_CREATE_SEC);

        Instant startedAt = Instant.now();
        Instant expectedTime = extractTimeUtils.getExpectedTime(startedAt);

        assertEquals(TIME_TO_CREATE_SEC, ChronoUnit.SECONDS.between(startedAt, expectedTime));
    }

    @Test
    public void getExpiryTime() {
        Instant createdAt = Instant.now();
        Instant expiryTime = extractTimeUtils.getExpiryTime(createdAt);

        assertEquals(EXTRACT_INTERVAL, ChronoUnit.HOURS.between(createdAt, expiryTime));
    }

    private List<ProductHierarchyNode> deserialize(String jsonFile) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(new File(jsonFile), new TypeReference<List<ProductHierarchyNode>>() {
        });
    }


}