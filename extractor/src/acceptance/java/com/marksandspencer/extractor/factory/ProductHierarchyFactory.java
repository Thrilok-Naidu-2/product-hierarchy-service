package com.marksandspencer.extractor.factory;

import com.marksandspencer.helper.FileUtils;
import org.springframework.stereotype.Component;



@Component
public class ProductHierarchyFactory {
    private static final String i0160Message_insertMessage = "sample-product.xml";

    private static final String i0160Message_updateMessage = "sample-producthierarchy.xml";

    private static final String i0160Message_deleteMessage = "sample-producthierarchy.xml";

    public static String getI0160Message_CompleteMessage() {
        return  FileUtils.readFile(i0160Message_insertMessage);

    }

    public static String getI0160Message_updateMessage() {
        return FileUtils.readFile(i0160Message_updateMessage);
    }

    public static String getI0160Message_deleteMessage() {
        return i0160Message_deleteMessage;
    }
}
