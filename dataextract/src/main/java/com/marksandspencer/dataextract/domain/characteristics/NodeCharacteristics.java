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
        "attributes"})
@Document(collection = "ProductHierarchyCharacteristics")
public class NodeCharacteristics {

    @Id
    @JsonProperty
    private String id;

    @JsonProperty
    private boolean staffDiscount;

    @JsonProperty
    private boolean giftReceipt;

    @JsonProperty
    private String wasteDiscountPerc;

    @JsonProperty
    private String vatTaxCode;

    @JsonProperty
    private List<NodeAttribute> attributes;

    public NodeCharacteristics() {
    }

    public NodeCharacteristics(String id, boolean staffDiscount, boolean giftReceipt, String wasteDiscountPerc, String vatTaxCode, List<NodeAttribute> attributes) {
        this.id = id;
        this.staffDiscount = staffDiscount;
        this.giftReceipt = giftReceipt;
        this.wasteDiscountPerc = wasteDiscountPerc;
        this.vatTaxCode = vatTaxCode;
        this.attributes = attributes;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<NodeAttribute> getAttributes() {
        return attributes;
    }

    public void setAttributes(List<NodeAttribute> attributes) {
        this.attributes = attributes;
    }

    public Boolean getStaffDiscount() {
        return staffDiscount;
    }

    public void setStaffDiscount(boolean staffDiscount) {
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
                + ", attributes=" + attributes
                + '}';
    }
}
