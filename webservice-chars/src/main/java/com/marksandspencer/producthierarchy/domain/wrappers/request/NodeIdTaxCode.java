package com.marksandspencer.producthierarchy.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeId",
        "taxCode"
        })
public class NodeIdTaxCode {

    private String nodeId;

    private String taxCode;

    public NodeIdTaxCode() {}

    public NodeIdTaxCode(final String nodeId, final String taxCode) {
        this.nodeId = nodeId;
        this.taxCode = taxCode;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getTaxCode() {
        return taxCode;

    }

    public void setTaxCode(String taxCode) {
        this.taxCode = taxCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeIdTaxCode that = (NodeIdTaxCode) o;

        return new EqualsBuilder()
                .append(nodeId, that.nodeId)
                .append(taxCode, that.taxCode)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeId)
                .append(taxCode)
                .toHashCode();
    }


    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("nodeId", nodeId)
                .append("taxCode", taxCode)
                .toString();
    }
}
