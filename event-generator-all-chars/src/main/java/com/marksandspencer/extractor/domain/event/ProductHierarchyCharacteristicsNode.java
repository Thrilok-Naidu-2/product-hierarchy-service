package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.extractor.domain.AttributeValues;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "id",
        "staffDiscount",
        "giftReceipt",
        "wasteDiscountPerc",
        "vatTaxCode",
        "attributes",
        "hospitalityInd",
        "reportSeqNr"})
public class ProductHierarchyCharacteristicsNode {

    @JsonProperty
    private String id;

    @JsonProperty
    private String staffDiscount;

    @JsonProperty
    private Boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    @JsonProperty
    private String vatTaxCode;

    @JsonProperty
    private List<AttributeValues> attributes;

    @JsonProperty
    private String hospitalityInd;

    @JsonProperty
    private String reportSeqNr;

    public ProductHierarchyCharacteristicsNode() {
    }

    public ProductHierarchyCharacteristicsNode(final String id, final String staffDiscount, final boolean giftReceipt, final String wasteDiscountPerc, final String vatTaxCode, final List<AttributeValues> attributes, final String hospitalityInd, final String reportSeqNr) {
        this.id = id;
        this.staffDiscount = staffDiscount;
        this.giftReceipt = giftReceipt;
        this.wasteDiscountPerc = wasteDiscountPerc;
        this.vatTaxCode = vatTaxCode;
        this.attributes = attributes;
        this.hospitalityInd = hospitalityInd;
        this.reportSeqNr = reportSeqNr;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(String staffDiscount) {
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

    public void setVatTaxCode(String vatTaxCode) {
        this.vatTaxCode = vatTaxCode;
    }

    public List<AttributeValues> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<AttributeValues> attributes) {
        this.attributes = attributes;
    }

    public String getHospitalityInd() {
        return hospitalityInd;
    }

    public void setHospitalityInd(String hospitalityInd) {
        this.hospitalityInd = hospitalityInd;
    }

    public String getReportSeqNr() {
        return reportSeqNr;
    }

    public void setReportSeqNr(String reportSeqNr) {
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

        final ProductHierarchyCharacteristicsNode node = (ProductHierarchyCharacteristicsNode) o;

        return new EqualsBuilder()
                .append(id, node.id)
                .append(staffDiscount, node.staffDiscount)
                .append(giftReceipt, node.giftReceipt)
                .append(wasteDiscountPerc, node.wasteDiscountPerc)
                .append(vatTaxCode, node.vatTaxCode)
                .append(attributes, node.attributes)
                .append(hospitalityInd, node.hospitalityInd)
                .append(reportSeqNr, node.reportSeqNr)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(staffDiscount)
                .append(giftReceipt)
                .append(wasteDiscountPerc)
                .append(vatTaxCode)
                .append(attributes)
                .append(hospitalityInd)
                .append(reportSeqNr)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductHierarchyCharacteristicsNode{"
                + "id='" + id + '\''
                + ", staffDiscount='" + staffDiscount + '\''
                + ", giftReceipt='" + giftReceipt + '\''
                + ", wasteDiscountPerc='" + wasteDiscountPerc + '\''
                + ", vatTaxCode=" + vatTaxCode + '\''
                + ", attributes=" + attributes + '\''
                + ", hospitalityInd=" + hospitalityInd + '\''
                + ", reportSeqNr=" + reportSeqNr
                + '}';
    }
}
