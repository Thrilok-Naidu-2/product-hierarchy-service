package com.marksandspencer.stack.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marksandspencer.stack.domain.Placeholder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "#{@applicationConfig.getCharacteristicsCollectionName()}")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeCharacteristicsPlaceholder extends Placeholder {

    private String staffDiscount;

    private Boolean giftReceipt;

    private String wasteDiscountPerc;

    private String vatTaxCode;

    public String getStaffDiscount() {
        return staffDiscount;
    }

    public Boolean getGiftReceipt() {
        return giftReceipt;
    }

    public String getWasteDiscountPerc() {
        return wasteDiscountPerc;
    }

    public String getVatTaxCode() {
        return vatTaxCode;
    }

    private List<NodeAttributePlaceholder> attributes;

    public List<NodeAttributePlaceholder> getAttributes() {
        return attributes;
    }

    private String hospitalityInd;

    private String reportSeqNr;

    public String getHospitalityInd() {
        return hospitalityInd;
    }

    public String getReportSeqNr() {
        return reportSeqNr;
    }

}
