package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "Unique ID of the node within the hierarchy. Mapped from I0160 ArtHierNode/HierNode")
    private String nodeID;

    @JsonProperty
    @Schema(description = "This defines the amount of staff discount, and could be a percentage later. Hence just taking the values as exposed from SAP .Mapped from I0160 ArtHierNode/ArtHierNodeAttributes/AttGroup = GRD01 and first char of AttValue, OR AttGroup = FRD01 and first char of AttValue")
    private String staffDiscount;

    @JsonProperty
    @Schema(description = "Defines if gift receipt is allowed. True = gift receipt allowed for all products in the hierarchy node. Mapped from I0160 ArtHierNode/ArtHierNodeAttributes/AttGroup = GRD01 or FRD01 and 2nd char of AttValue. If 2nd char = Y then set to true, else to false")
    private Boolean giftReceipt;

    @JsonProperty
    @Schema(description = "Defines if staff waste discount is allowed. True = waste discount is allowed for all products in the hierarchy node. Mapped from I0160 ArtHierNode/ArtHierNodeAttributes/AttGroup = FRD01 and 3rd char of AttValue."
            + " If 3rd char = A then set to 50%, if 3rd char = B then set to 75%, ")
    private String wasteDiscountPerc;

    @JsonProperty
    @Schema(description = "Defines the tax code to be used if the product can not be identified and therefore the sale is seen as a department sale. Mapped from a table maintained in the cloud")
    private String vatTaxCode;

    @JsonProperty
    @Schema(description = "Defines where a category is used in hospitality. Mapped from I0160 ArtHierNode/ArtHierNodeAttributes/AttGroup = FRD01 and 8th char of AttValue. H = hospitality, S = hybrid, 'O' = core. If blank drop the attribute - it can assume to be core, as core is the default")
    private HospitalityIndicator hospitalityInd;

    @JsonProperty
    @Schema(description = "Reporting sequence number for legacy reports - TACTICAL as should be mastered in reporting application. Provides a priority for the report. Mapped from I0160 ArtHierNode/ArtHierNodeAttributes/AttGroup = FRD01 and 1st and 2nd char of AttValue.")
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

    public Boolean isGiftReceipt() {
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

    public NodeCharacteristics(final String nodeID, final String staffDiscount, final Boolean giftReceipt, final String wasteDiscountPerc, final String vatTaxCode, final HospitalityIndicator hospitalityInd, final String reportSeqNr) {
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
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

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
