package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MdInterfaceItemComparatorTest {

    @Test
    public void testMdInterfaceItemsAreSortedByCreationDate() {
        List<I0882Message.MdInterfaceItem> mdInterfaceItems = new ArrayList<>();

        I0882Message.MdInterfaceItem mdInterfaceItem1 = createMdInterfaceItem("11111", "20180628", "080136");
        I0882Message.MdInterfaceItem mdInterfaceItem2 = createMdInterfaceItem("22222", "20180629", "080136");
        I0882Message.MdInterfaceItem mdInterfaceItem3 = createMdInterfaceItem("33333", "20180630", "080139");

        mdInterfaceItems.add(mdInterfaceItem3);
        mdInterfaceItems.add(mdInterfaceItem1);
        mdInterfaceItems.add(mdInterfaceItem2);

        Collections.sort(mdInterfaceItems, new MdInterfaceItemComparator());

        assertEquals("33333", mdInterfaceItems.get(mdInterfaceItems.size() - 1).getiDocNum());
    }

    private I0882Message.MdInterfaceItem createMdInterfaceItem(final String iDocNumber, final String creationDate, final String creationTime) {

        I0882Message.MdInterfaceItem mdInterfaceItem = new I0882Message.MdInterfaceItem();

        mdInterfaceItem.setiDocNum(iDocNumber);
        mdInterfaceItem.setiDocCreationDate(creationDate);
        mdInterfaceItem.setiDocCreationTime(creationTime);

        return mdInterfaceItem;
    }
}