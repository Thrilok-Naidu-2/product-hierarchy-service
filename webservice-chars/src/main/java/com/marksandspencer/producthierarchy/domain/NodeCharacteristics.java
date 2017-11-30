package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeID",
        "staffDiscount",
        "giftReceipt",
        "wasteDiscountPerc"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {
    @Id
    @JsonProperty
    private String nodeID;

    @JsonProperty
    private boolean staffDiscount;

    @JsonProperty
    private boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    public String getNodeID() {
        return nodeID;
    }

    public void setNodeID(String nodeID) {
        this.nodeID = nodeID;
    }

    public boolean isStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(boolean staffDiscount) {
        this.staffDiscount = staffDiscount;
    }

    public boolean isGiftReceipt() {
        return giftReceipt;
    }

    public void setGiftReceipt(boolean giftReceipt) {
        this.giftReceipt = giftReceipt;
    }

    public String getWasteDiscountPerc() {
        return wasteDiscountPerc;
    }

    public void setWasteDiscountPerc(String wasteDiscountPerc) {
        this.wasteDiscountPerc = wasteDiscountPerc;
    }

    public NodeCharacteristics(final String nodeID, final boolean staffDiscount, final boolean giftReceipt, final String wasteDiscountPerc) {
        this.nodeID = nodeID;
        this.staffDiscount = staffDiscount;
        this.giftReceipt = giftReceipt;
        this.wasteDiscountPerc = wasteDiscountPerc;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final NodeCharacteristics node = (NodeCharacteristics) o;

        return new EqualsBuilder()
                .append(nodeID, node.nodeID)
                .append(staffDiscount, node.staffDiscount)
                .append(giftReceipt, node.giftReceipt)
                .append(wasteDiscountPerc, node.wasteDiscountPerc)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeID)
                .append(staffDiscount)
                .append(giftReceipt)
                .append(wasteDiscountPerc)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeCharacteristics{"
                + "ID='" + nodeID + '\''
                + ", staffDiscount='" + staffDiscount + '\''
                + ", giftReceipt='" + giftReceipt + '\''
                + ", wasteDiscountPerc=" + wasteDiscountPerc
                + '}';
    }
}
