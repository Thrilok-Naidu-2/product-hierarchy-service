package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.ProducthierarchyDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.Rule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.rules.ExpectedException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

	private final DataIntegrityProcessor producthierarchyDataIntegrityProcessor = mock(ProducthierarchyDataIntegrityProcessor.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);

	private final I0882Parser i0882Parser = new I0882Parser(commonUtils, producthierarchyDataIntegrityProcessor);

	@Rule
	public ExpectedException expectedEx = ExpectedException.none();

	final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsList();

	public static I0882Message message;

	public static I0882Message locationMessage;

	public static I0882Message messageWithoutMdInterface;

	public static I0882Message messageWithoutMdHeader;

	public static I0882Message messageWithInvalidDateRange;

	public static I0882Message messageWithDateRangeExceedsMaximum;

	@BeforeAll
	public static void getMessage() {
		message = I0882MessageCreator.createBareMinimumI0882Message();
		locationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
		messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
		messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
		messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
		messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
	}

	@Test
	public void testParseMessageToDataIntegrityResult() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
		assertEquals(1, actualResults.size());
		assertEquals("WMATGRP01_0000001261199274", actualResults.get(0).getSourceTransactionId());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultWithoutMdHeader() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader));
		assertEquals(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY, exception.getMessage());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultWithoutMdInterface() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface));
		assertEquals(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY, exception.getMessage());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultForI0006() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(locationMessage);
		verify(producthierarchyDataIntegrityProcessor, times(0)).getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		);
		assertEquals(0, actualResults.size());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultWithInvalidDateRange() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultWithDateRangeExceedsMaximum() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testShouldNotParseMessageToDataIntegrityResultWithInvalidFranchiseName() throws Exception {
		when(producthierarchyDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
		I0882Message i0882Message = message;
		i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
		Throwable exception = assertThrows(Exception.class, () -> i0882Parser.parseMessageToDataIntegrityResult(i0882Message));
		assertEquals(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID, exception.getMessage());
	}
}