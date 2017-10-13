package com.marksandspencer.producthierarchy.controller;

import com.marksandspencer.producthierarchy.cache.ProductHierarchyCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/producthierarchy/v1/cache")
public class CacheController {

    private final ProductHierarchyCache productHierarchyCache;

    @Autowired
    public CacheController(ProductHierarchyCache productHierarchyCache) {
        this.productHierarchyCache = productHierarchyCache;
    }

    @RequestMapping(value = "/refresh", method = RequestMethod.PUT)
    public void refresh() {
        productHierarchyCache.refresh();
    }

}
