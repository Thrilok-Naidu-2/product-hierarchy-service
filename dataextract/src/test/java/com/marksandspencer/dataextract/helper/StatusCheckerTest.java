package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.DataExtractStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.marksandspencer.dataextract.configuration.Constant.EXTRACT_NAME;
import static com.marksandspencer.dataextract.domain.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.ExtractStatus.IN_PROGRESS;
import static com.marksandspencer.dataextract.domain.ExtractStatus.STARTED;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

@RunWith(MockitoJUnitRunner.class)
public class StatusCheckerTest {

    private static final int  EXTRACT_INTERVAL = 8;

    @Mock
    private ExtractUtility extractUtility;

    @InjectMocks
    private StatusChecker statusChecker;

    @Before
    public void setup() {
        setField(statusChecker, "extractInterval", EXTRACT_INTERVAL);

        when(extractUtility.getCurrentTime()).thenReturn(Instant.now());
    }

    @Test
    public void shouldFlagAsRunningWhenExtractStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), STARTED);

        final boolean isRunning = statusChecker.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldFlagAsRunningWhenExtractInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), IN_PROGRESS);

        final boolean isRunning = statusChecker.isDataExtractionRunning(dataExtractStatus);

        assertTrue(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractCompleted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);

        final boolean isRunning = statusChecker.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningWhenExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), FAILED);

        final boolean isRunning = statusChecker.isDataExtractionRunning(dataExtractStatus);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNotFlagAsRunningBeforeFirstExtract() {

        final boolean isRunning = statusChecker.isDataExtractionRunning(null);

        assertFalse(isRunning);
    }

    @Test
    public void shouldNeedNewExtractAtFirstTime() {

        final boolean needNewExtract = statusChecker.needNewExtract(null);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractFailed() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), FAILED);

        final boolean needNewExtract = statusChecker.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNeedNewExtractWhenLastGeneratedExtractHasExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getExpiredTime(), COMPLETED);

        final boolean needNewExtract = statusChecker.needNewExtract(dataExtractStatus);

        assertTrue(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractWhenLastGeneratedExtractHasNotExpired() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), COMPLETED);

        final boolean needNewExtract = statusChecker.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfJustStarted() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), STARTED);

        final boolean needNewExtract = statusChecker.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    @Test
    public void shouldNotNeedNewExtractIfInProgress() {
        final DataExtractStatus dataExtractStatus = new DataExtractStatus(EXTRACT_NAME, getNotExpiredTime(), IN_PROGRESS);

        final boolean needNewExtract = statusChecker.needNewExtract(dataExtractStatus);

        assertFalse(needNewExtract);
    }

    private Instant getExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL + 1, ChronoUnit.HOURS);
    }

    private Instant getNotExpiredTime() {
        return Instant.now().minus(EXTRACT_INTERVAL - 1, ChronoUnit.HOURS);
    }

}