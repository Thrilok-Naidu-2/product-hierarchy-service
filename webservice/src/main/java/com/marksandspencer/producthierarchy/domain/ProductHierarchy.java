package com.marksandspencer.producthierarchy.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * Created by c2072347 on 15/05/2017.
 */
public class ProductHierarchy {

    /*
    Just a temporary placeholder.To be changed as per requirement
     */

    @Id
    @Field(value = "_id")
    @JsonProperty
    private String productHierarchyId;

    public String getProductHierarchyId() {
        return productHierarchyId;
    }

    public void setProductHierarchyId(final String productHierarchyId) {
        this.productHierarchyId = productHierarchyId;
    }
}
