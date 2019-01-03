package com.marksandspencer.stack.domain;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getNodeCollectionName()}")
public class ProductHierarchyPlaceholder extends Placeholder {

}