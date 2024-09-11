package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0882Message;

import java.util.Comparator;

public class MdInterfaceItemComparator implements Comparator<I0882Message.MdInterfaceItem> {

    public static final String DATETIME_PATTERN = "yyyyMMdd HHmmss";

    public int compare(I0882Message.MdInterfaceItem mdInterfaceItem1, I0882Message.MdInterfaceItem mdInterfaceItem2) {
        return (mdInterfaceItem1 == null) ? -1 : ((mdInterfaceItem2 == null) ? 1 :
                (DataReconciliationHelper.getInstantForDateTime(combineIDocCreationDateAndTime(mdInterfaceItem1), DATETIME_PATTERN))
                        .compareTo(DataReconciliationHelper.getInstantForDateTime(combineIDocCreationDateAndTime(mdInterfaceItem2), DATETIME_PATTERN)));
    }

    private String combineIDocCreationDateAndTime(I0882Message.MdInterfaceItem mdInterfaceItem1) {
        return mdInterfaceItem1.getiDocCreationDate() + " " + mdInterfaceItem1.getiDocCreationTime();
    }
}