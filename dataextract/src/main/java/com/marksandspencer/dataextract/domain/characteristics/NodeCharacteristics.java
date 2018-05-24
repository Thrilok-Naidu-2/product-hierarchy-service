package com.marksandspencer.dataextract.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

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
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {

    @Id
    @JsonProperty
    private String id;

    @JsonProperty
    private StaffDiscountIndicator staffDiscount;

    @JsonProperty
    private boolean giftReceipt;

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

    public NodeCharacteristics() {
    }

    public NodeCharacteristics(String id, StaffDiscountIndicator staffDiscount, boolean giftReceipt, String wasteDiscountPerc, String vatTaxCode, List<NodeAttribute> attributes, HospitalityIndicator hospitalityInd, String reportSeqNr) {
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

    public StaffDiscountIndicator getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(final StaffDiscountIndicator staffDiscount) {
        this.staffDiscount = staffDiscount;
    }

    public Boolean getGiftReceipt() {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeCharacteristics that = (NodeCharacteristics) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(staffDiscount, that.staffDiscount)
                .append(giftReceipt, that.giftReceipt)
                .append(wasteDiscountPerc, that.wasteDiscountPerc)
                .append(vatTaxCode, that.vatTaxCode)
                .append(attributes, that.attributes)
                .append(hospitalityInd, that.hospitalityInd)
                .append(reportSeqNr, that.reportSeqNr)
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
        return "NodeCharacteristics{"
                + "id='" + id + '\''
                + ", staffDiscount=" + staffDiscount
                + ", giftReceipt=" + giftReceipt
                + ", wasteDiscountPerc='" + wasteDiscountPerc
                + ", vatTaxCode='" + vatTaxCode + '\''
                + ", hospitalityInd='" + hospitalityInd + '\''
                + ", reportSeqNr='" + reportSeqNr + '\''
                + '}';
    }

    public List<NodeAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(final List<NodeAttribute> attributes) {
        this.attributes = attributes;
    }
}
