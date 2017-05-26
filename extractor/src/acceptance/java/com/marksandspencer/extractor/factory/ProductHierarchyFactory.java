package com.marksandspencer.extractor.factory;

import com.marksandspencer.helper.FileUtils;
import org.springframework.stereotype.Component;



@Component
public class ProductHierarchyFactory {
    private static final String productHierarchyFileName = "sample-producthierarchy.xml";


    public static String getI0160Message_CompleteMessage() {
        return  FileUtils.readFile(productHierarchyFileName);

    }

}
