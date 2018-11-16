package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

/**
 * Used to make consistent response for json .
 */
@JsonRootName(value = "productHierarchyCount")
public class ProductHierarchyCountResponse {

	/**
	 * The count.
	 */
	@JsonProperty

	private long count;

	public ProductHierarchyCountResponse(final long count) {
		this.count = count;
	}

	@Override
	public String toString() {
		return "ProductHierarchyCountResponse{"
				+ "count=" + count
				+ '}';
	}

	public long getCount() {
		return count;
	}

	public void setCount(final long count) {
		this.count = count;
	}
}
