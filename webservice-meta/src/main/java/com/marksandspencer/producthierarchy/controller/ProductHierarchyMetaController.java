package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyIntegrityData;
import com.marksandspencer.producthierarchy.domain.response.ProductHierarchyCountResponse;
import com.marksandspencer.producthierarchy.exception.ValidationException;
import com.marksandspencer.producthierarchy.service.ProductHierarchyMetaService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class ProductHierarchyMetaController {

	private final ProductHierarchyMetaService productHierarchyMetaService;

	ProductHierarchyMetaController(final ProductHierarchyMetaService productHierarchyMetaService) {
		this.productHierarchyMetaService = productHierarchyMetaService;
	}

	/**
	 * Get ProductHierarchy count.
	 * @return {@link ProductHierarchyCountResponse}
	 */
	@RequestMapping(value = "/v1/count", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductHierarchyCountResponse> getProductHierarchyCount(@RequestParam(value="interfaceType") String interfaceType) {
		return new ResponseEntity(productHierarchyMetaService.getProductHierarchyCount(interfaceType), HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "fromDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy"),
			@ApiImplicitParam(name = "toDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy")})
	@RequestMapping(value = "/v1/data/integrity", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<ProductHierarchyIntegrityData> getDataIntegrityStatusForIdocNumbers(
			@RequestParam(required = true, value = "fromDate", defaultValue = "") final String fromDate,
			@RequestParam(required = true, value = "toDate", defaultValue = "") final String toDate,
			@RequestParam(required = true) MultipartFile file) {
		ProductHierarchyIntegrityData result = null;
		try {

			result = productHierarchyMetaService.reconcileProductHierarchyData(fromDate, toDate, file);
		} catch (IOException e) {
			throw new ValidationException("Unable to read file Contents" + e.getMessage());
		} catch (ParseException e) {
			throw new ValidationException("Unable to parse date " + e.getMessage());
		}
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "fromDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy"),
			@ApiImplicitParam(name = "toDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy")})
	@RequestMapping(value = "/v1/data/integrity", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<ProductHierarchyIntegrityData> getProductHierarchyIntegrityDataListForDateRange(
			@RequestParam(required = true, value = "fromDate", defaultValue = "") final String fromDate,
			@RequestParam(required = true, value = "toDate", defaultValue = "") final String toDate) {
		ProductHierarchyIntegrityData result = null;
		result = productHierarchyMetaService.getProductHierarchyIntegrityDataForDateRange(fromDate, toDate);
		return new ResponseEntity(result, HttpStatus.OK);
	}
}