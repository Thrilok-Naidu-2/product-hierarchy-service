package com.marksandspencer.stack.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ProductHierarchy")
public class ProductHierarchyPlaceholder {

    @Id
    private String value;

}