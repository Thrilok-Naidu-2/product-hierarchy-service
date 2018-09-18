package com.marksandspencer.producthierarchy.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.producthierarchy.domain.NodeCharacteristics;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.domain.PageImpl;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "nodeCharacteristics")
public class NodeCharacteristicsList {

    @JsonProperty("listing")
    private PageImpl<NodeCharacteristics> listing;

    public NodeCharacteristicsList() {
    }

    public NodeCharacteristicsList(final PageImpl<NodeCharacteristics> listing) {
        this.listing = listing;
    }

    public PageImpl<NodeCharacteristics> getListing() {
        return listing;
    }

    public void setListing(PageImpl<NodeCharacteristics> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("listing", listing)
                .toString();
    }
}
