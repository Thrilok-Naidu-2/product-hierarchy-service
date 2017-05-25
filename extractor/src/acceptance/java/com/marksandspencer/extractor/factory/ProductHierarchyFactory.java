package com.marksandspencer.extractor.factory;

import com.marksandspencer.helper.FileUtils;
import org.springframework.stereotype.Component;



@Component
public class ProductHierarchyFactory {
    private static final String productHierarchyFileName = "sample-producthierarchy.xml";

    private static final String productFileName_changed = "sample-product-updated.xml";

    public static String getI0016Message_SingleArticle_001() {
        return  FileUtils.readFile(productHierarchyFileName);

    }

    public static String getI0160Message_CompleteMessage() {
        return  FileUtils.readFile(productHierarchyFileName);

    }

    /*public  static ProductHierarchy getProduct_001() {
        final ProductHierarchy productHierarchy = new ProductHierarchy();
        productHierarchy.setChildNode(new Node());
        product.setParentArticleNo("000000000021200085");
        product.setArticleType("Hard Goods");
        product.setMerchandiseCat("A51020102");
        product.setArticleCategory("Variant");
        product.setWeight("0.000");
        product.setArticleDescription("1136  PANA PTX60 H/THEA  Y0, 1SIZE");
        product.setStatus("Production");
        final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMdd");
        final LocalDate lDate = LocalDate.parse("20110217", format);
        product.setCreatedOn(lDate);

        final Instant instant = Instant.parse("2017-03-14T13:23:03Z");
        final LocalDateTime result = LocalDateTime.ofInstant(instant, ZoneId.of(ZoneOffset.UTC.getId()));
        product.setCreatedTimestamp(result);
        final LocalDate lDate2 = LocalDate.parse("20170314", format);
        product.setLastChange(lDate2);
        return product;
    }*/




}
