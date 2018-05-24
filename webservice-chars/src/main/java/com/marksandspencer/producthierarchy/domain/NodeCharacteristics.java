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
        "wasteDiscountPerc",
        "vatTaxCode",
        "hospitalityInd",
        "reportSeqNr"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {
    @Id
    @JsonProperty
    private String nodeID;

    @JsonProperty
    private StaffDiscountIndicator staffDiscount;

    @JsonProperty
    private boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    @JsonProperty
    private String vatTaxCode;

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

    public StaffDiscountIndicator getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(final StaffDiscountIndicator staffDiscount) {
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

    public String getVatTaxCode() {
        return vatTaxCode;
    }

    public void setVatTaxCode(final String vatTaxCode) {
        this.vatTaxCode = vatTaxCode;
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

    public NodeCharacteristics(final String nodeID, final StaffDiscountIndicator staffDiscount, final boolean giftReceipt, final String wasteDiscountPerc, final String vatTaxCode, final HospitalityIndicator hospitalityInd, final String reportSeqNr) {
        this.nodeID = nodeID;
        this.staffDiscount = staffDiscount;
        this.giftReceipt = giftReceipt;
        this.wasteDiscountPerc = wasteDiscountPerc;
        this.vatTaxCode = vatTaxCode;
        this.hospitalityInd = hospitalityInd;
        this.reportSeqNr = reportSeqNr;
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
                .append(vatTaxCode, node.vatTaxCode)
                .append(hospitalityInd, node.hospitalityInd)
                .append(reportSeqNr, node.reportSeqNr)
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
                .append(hospitalityInd)
                .append(reportSeqNr)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeCharacteristics{"
                + "ID='" + nodeID + '\''
                + ", staffDiscount='" + staffDiscount + '\''
                + ", giftReceipt='" + giftReceipt + '\''
                + ", wasteDiscountPerc=" + wasteDiscountPerc + '\''
                + ", vatTaxCode=" + vatTaxCode
                + ", hospitalityInd=" + hospitalityInd
                + ", reportSeqNr=" + reportSeqNr
                + '}';
    }
}
