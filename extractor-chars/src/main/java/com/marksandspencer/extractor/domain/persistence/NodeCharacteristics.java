package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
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
        "vatTaxCode",
        "attributes",
        "reportSeqNr"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {

    @Id
    @JsonProperty
    private String nodeID;

    @LastModifiedDate
    private Instant lastUpdated;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    private String messageId;

    private String sourceTransactionId;

    @JsonProperty
    private String staffDiscount;

    @JsonProperty
    private Boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    @JsonProperty
    private String vatTaxCode;

    @JsonProperty
     private List<NodeAttribute> attributes;

    @JsonProperty
    private HospitalityIndicator hospitalityInd;

    @JsonProperty
    private String reportSeqNr;

    public String getNodeID() {
        return nodeID;
    }

    public void setNodeID(String nodeID) {
        this.nodeID = nodeID;
    }

    public String getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(final String staffDiscount) {
        this.staffDiscount = staffDiscount;
    }

    public Boolean getGiftReceipt() {
        return giftReceipt;
    }

    public void setGiftReceipt(Boolean giftReceipt) {
        this.giftReceipt = giftReceipt;
    }

    public String getWasteDiscountPerc() {
        return wasteDiscountPerc;
    }

    public void setWasteDiscountPerc(String wasteDiscountPerc) {
        this.wasteDiscountPerc = wasteDiscountPerc;
    }

    public String getVatTaxCode() {
        return vatTaxCode;
    }

    public void setVatTaxCode(final String vatTaxCode) {
        this.vatTaxCode = vatTaxCode;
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

    public HospitalityIndicator getHospitalityInd() {
        return hospitalityInd;
    }

    public void setHospitalityInd(final HospitalityIndicator hospitalityInd) {
        this.hospitalityInd = hospitalityInd;
    }

    public String getReportSeqNr() {
        return reportSeqNr;
    }

    public void setReportSeqNr(final String reportSeqNr) {
        this.reportSeqNr = reportSeqNr;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        NodeCharacteristics that = (NodeCharacteristics) o;

        return new EqualsBuilder()
                .append(nodeID, that.nodeID)
                .append(staffDiscount, that.staffDiscount)
                .append(giftReceipt, that.giftReceipt)
                .append(wasteDiscountPerc, that.wasteDiscountPerc)
                .append(vatTaxCode, that.vatTaxCode)
                .append(messageId, that.messageId)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(sourceTransactionId, that.sourceTransactionId)
                .append(attributes, that.attributes)
                .append(hospitalityInd, that.hospitalityInd)
                .append(reportSeqNr, that.reportSeqNr)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeID)
                .append(staffDiscount)
                .append(giftReceipt)
                .append(wasteDiscountPerc)
                .append(vatTaxCode)
                .append(messageId)
                .append(lastUpdatedSource)
                .append(sourceTransactionId)
                .append(attributes)
                .append(hospitalityInd)
                .append(reportSeqNr)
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
                .append("vatTaxCode", vatTaxCode)
                .append("attributes", attributes)
                .append("hospitalityInd", hospitalityInd)
                .append("reportSeqNr", reportSeqNr)
                .toString();
    }

    public List<NodeAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(final List<NodeAttribute> attributes) {
        this.attributes = attributes;
    }
}