package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import com.marksandspencer.producthierarchy.domain.wrappers.response.SourceTransactionIds;
import com.marksandspencer.producthierarchy.factory.ProductHierarchyFactory;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyIntegrityDataRepository;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyMetaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
//import org.junit.Rule;
import org.junit.jupiter.api.Test;
//import org.junit.rules.ExpectedException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.scheduling.annotation.AsyncResult;

import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
//import static org.junit.Assert.assertThat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductHierarchyMetaServiceTest {

	public static final String COMPLETED = "Completed";

	public static final String DATA = "data";

	public static final String FILENAME_TXT = "filename.txt";

	public static final String TEXT_PLAIN = "text/plain";

	public static final String STARTED = "Started";

//	@Rule
//	public ExpectedException thrown = ExpectedException.none();

	private final List<SourceTransactionIds> defaultSourceTransactionIDs = ProductHierarchyFactory.getSourceTransactionIds();

	private ProductHierarchyMetaService productHierarchyMetaService;

	private final ProductHierarchyRepository productHierarchyRepository = mock(ProductHierarchyRepository.class);

	private final ProductHierarchyIntegrityDataRepository productHierarchyIntegrityDataRepository = mock(ProductHierarchyIntegrityDataRepository.class);

	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final LocalDate dateFrom = LocalDate.parse(fromDateStr, formatter);

	private final LocalDate dateTo = LocalDate.parse(toDateStr, formatter);

	private final ProductHierarchyIntegrityData defaultProductHierarchyIntegrityData = ProductHierarchyFactory.getProductHierarchyIntegrityData();

	@BeforeEach
	public void setup() {
		productHierarchyMetaService = new ProductHierarchyMetaServiceImpl(productHierarchyRepository, productHierarchyIntegrityDataRepository);
	}

	@Test
	public void shouldGetProductHierarchyCount() {
		when(productHierarchyRepository.count()).thenReturn(100L);
		final ProductHierarchyCountResponse response = productHierarchyMetaService.getProductHierarchyCount();
		assertThat(response.getCount(), is(100L));
	}

	@Test
	public void shouldReturnCompletedIfCheckAlreadyCompleted() throws IOException, ParseException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultProductHierarchyIntegrityData);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductHierarchyIntegrityData result = productHierarchyMetaService.reconcileProductHierarchyData(fromDateStr, toDateStr, firstFile);
		verify(productHierarchyIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), COMPLETED);
		assertEquals(result.getAdditionalIDocsInCSV().contains("0000001641373308"), true);
		assertEquals(result.getAdditionalIDocsInDB().contains("0000001643171231"), true);

	}

	@Test
	public void shouldReturnStartedIfCheckAlreadyStarted() throws IOException, ParseException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(ProductHierarchyFactory.getProductHierarchyIntegrityDataStarted());
		when(productHierarchyRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductHierarchyIntegrityData result = productHierarchyMetaService.reconcileProductHierarchyData(fromDateStr, toDateStr, firstFile);
		verify(productHierarchyIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertEquals(result.getAdditionalIDocsInCSV().isEmpty(), true);
		assertEquals(result.getAdditionalIDocsInDB().isEmpty(), true);
	}

	@Test
	public void shouldReturnStartedForNew() throws IOException, ParseException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productHierarchyRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231".getBytes());

		final ProductHierarchyIntegrityData result = productHierarchyMetaService.reconcileProductHierarchyData(fromDateStr, toDateStr, firstFile);
		verify(productHierarchyIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getStatus(), STARTED);
		assertNull(result.getAdditionalIDocsInCSV());
		assertNull(result.getAdditionalIDocsInDB());
	}


	@Test
	@Disabled
	public void shouldReturnAdditionalRecordsDataFromCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productHierarchyRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308\n0000001597522208".getBytes());

		CompletableFuture<AsyncResult<ProductHierarchyIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productHierarchyMetaService.startDataIntegrityCheckAsync(defaultProductHierarchyIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductHierarchyIntegrityData> result = future.get();
		assertTrue(result.isDone());

		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	@Disabled
	public void shouldReturnAdditionalRecordsDataFromDBAndCSV() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productHierarchyRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001597522208".getBytes());

		CompletableFuture<AsyncResult<ProductHierarchyIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productHierarchyMetaService.startDataIntegrityCheckAsync(defaultProductHierarchyIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductHierarchyIntegrityData> result = future.get();
		assertTrue(result.isDone());
		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().contains("0000001641373308"), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().contains("0000001597522208"), true);
	}

	@Test
	@Disabled
	public void shouldReturnNoAdditionalRecordsData() throws IOException, ParseException, ExecutionException, InterruptedException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productHierarchyRepository.findSourceTransactionIdsBetweenDates(dateFrom, dateTo)).thenReturn(defaultSourceTransactionIDs);
		MockMultipartFile firstFile = new MockMultipartFile(DATA, FILENAME_TXT, TEXT_PLAIN, "0000001643171231\n0000001641373308".getBytes());

		CompletableFuture<AsyncResult<ProductHierarchyIntegrityData>> future = new CompletableFuture<>();
		final ExecutorService executorService = newFixedThreadPool(1);
		executorService.submit(new Runnable() {
			@Override
			public void run() {
				future.complete(productHierarchyMetaService.startDataIntegrityCheckAsync(defaultProductHierarchyIntegrityData, firstFile));
			}
		});
		final AsyncResult<ProductHierarchyIntegrityData> result = future.get();
		assertTrue(result.isDone());
		assertEquals(result.get().getStatus(), COMPLETED);
		assertEquals(result.get().getAdditionalIDocsInDB().isEmpty(), true);
		assertEquals(result.get().getAdditionalIDocsInCSV().isEmpty(), true);
	}

	@Test
	public void shouldReturnProductHierarchtIntegrityDataForDateRange() throws IOException, ParseException {
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(null);
		when(productHierarchyIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo)).thenReturn(defaultProductHierarchyIntegrityData);

		final ProductHierarchyIntegrityData result = productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDateStr, toDateStr);
		verify(productHierarchyIntegrityDataRepository, times(1)).findByFromDateAndToDate(dateFrom, dateTo);
		assertEquals(result.getAdditionalIDocsInCSV(), defaultProductHierarchyIntegrityData.getAdditionalIDocsInCSV());
		assertEquals(result.getAdditionalIDocsInDB(), defaultProductHierarchyIntegrityData.getAdditionalIDocsInDB());
		assertEquals(result.getStatus(), defaultProductHierarchyIntegrityData.getStatus());

	}
}