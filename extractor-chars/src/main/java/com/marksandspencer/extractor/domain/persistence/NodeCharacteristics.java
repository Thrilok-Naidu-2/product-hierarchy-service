package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "nodeID",
        "staffDiscount",
        "giftReceipt",
        "wasteDiscountPerc",
        "attributes"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {

    @Id
    @JsonProperty
    private String nodeID;

    @LastModifiedDate
    private Instant lastUpdated;

    private Instant lastUpdatedSource;

    private String messageId;

    private String sourceTransactionId;

    @JsonProperty
    private boolean staffDiscount;

    @JsonProperty
    private boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    @JsonProperty
    private List<NodeAttribute> attributes;

    public String getNodeID() {
        return nodeID;
    }

    public void setNodeID(String nodeID) {
        this.nodeID = nodeID;
    }

    public boolean getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(boolean staffDiscount) {
        this.staffDiscount = staffDiscount;
    }

    public boolean getGiftReceipt() {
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

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public List<NodeAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<NodeAttribute> attributes) {
        this.attributes = attributes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeCharacteristics that = (NodeCharacteristics) o;

        return new EqualsBuilder()
                .append(nodeID, that.nodeID)
                .append(staffDiscount, that.staffDiscount)
                .append(giftReceipt, that.giftReceipt)
                .append(wasteDiscountPerc, that.wasteDiscountPerc)
                .append(messageId, that.messageId)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(sourceTransactionId, that.sourceTransactionId)
                .append(attributes, that.attributes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeID)
                .append(staffDiscount)
                .append(giftReceipt)
                .append(wasteDiscountPerc)
                .append(messageId)
                .append(lastUpdatedSource)
                .append(sourceTransactionId)
                .append(attributes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("nodeID", nodeID)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .append("sourceTransactionId", sourceTransactionId)
                .append("staffDiscount", staffDiscount)
                .append("giftReceipt", giftReceipt)
                .append("wasteDiscountPerc", wasteDiscountPerc)
                .append("attributes", attributes)
                .toString();
    }
}