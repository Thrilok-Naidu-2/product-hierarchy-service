package com.marksandspencer.producthierarchy.domain.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.domain.PageImpl;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "productHierarchyNode")
public class ProductHierarchyList {

    @JsonProperty("listing")
    private PageImpl<ProductHierarchyNode> listing;

    public ProductHierarchyList() {
    }

    public ProductHierarchyList(final PageImpl<ProductHierarchyNode> listing) {
        this.listing = listing;
    }

    public PageImpl<ProductHierarchyNode> getListing() {
        return listing;
    }

    public void setListing(PageImpl<ProductHierarchyNode> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("listing", listing)
                .toString();
    }
}
