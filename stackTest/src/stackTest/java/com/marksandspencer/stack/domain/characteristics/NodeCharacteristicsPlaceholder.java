package com.marksandspencer.stack.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.marksandspencer.stack.domain.Placeholder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "#{applicationConfig.getCharacteristicsCollectionName()}")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NodeCharacteristicsPlaceholder extends Placeholder {

    private boolean staffDiscount;

    private boolean giftReceipt;

    private String wasteDiscountPerc;

    private String vatTaxCode;

    public boolean getStaffDiscount() {
        return staffDiscount;
    }

    public boolean getGiftReceipt() {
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

}
