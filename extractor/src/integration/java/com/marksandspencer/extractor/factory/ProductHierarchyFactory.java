package com.marksandspencer.extractor.factory;

import com.marksandspencer.helper.FileUtils;
import org.springframework.stereotype.Component;


/**
 * Created by c2072347 on 21/04/2017.
 */
@Component
public class ProductHierarchyFactory {
    private static final String productFileName = "sample-product.xml";

    private static final String productFileName_changed = "sample-product-updated.xml";

    public static String getI0016Message_SingleArticle_001() {
        return  FileUtils.readFile(productFileName);

    }

    public static String getI0016Message_SingleArticle_001_Changed() {
        return  FileUtils.readFile(productFileName_changed);

    }



}
