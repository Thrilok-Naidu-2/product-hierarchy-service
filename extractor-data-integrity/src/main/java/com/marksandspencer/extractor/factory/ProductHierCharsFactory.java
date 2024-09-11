package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.ProductHierDelete;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchyChars;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProductHierCharsFactory {

    public static List<ProductHierarchyChars> buildHierChars() {
        List<ProductHierarchyChars> prodhierCharList = new ArrayList<>();
        ProductHierarchyChars prodhierChar = new ProductHierarchyChars();
        final ProductHierarchyChars prodhierChar1 = new ProductHierarchyChars();
        final ProductHierarchyChars prodhierChar2 = new ProductHierarchyChars();
        prodhierChar.setNodeId("F3-EX05");
        prodhierChar.setLastUpdated(Instant.now());
        prodhierCharList.add(prodhierChar);
        prodhierChar1.setNodeId("F3-EX06");
        prodhierChar1.setLastUpdated(Instant.now());
        prodhierCharList.add(prodhierChar1);
        prodhierChar2.setNodeId("F3-EX07");
        prodhierChar2.setLastUpdated(Instant.now());
        prodhierCharList.add(prodhierChar2);
        return prodhierCharList;
    }

    public static ProductHierDelete buildHierCharsDelete() {
        ProductHierDelete prodhierCharDel = new ProductHierDelete();
        prodhierCharDel.setNodeID(Arrays.asList("F5-F05", "F5-F03"));
        prodhierCharDel.setLastUpdated(Instant.now());
        prodhierCharDel.setSourceTransactionId("0000000636165327");
        return prodhierCharDel;
    }
}
