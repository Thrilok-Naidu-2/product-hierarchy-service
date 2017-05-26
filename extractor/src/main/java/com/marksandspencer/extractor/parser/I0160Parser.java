package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0160Message;
import com.marksandspencer.extractor.domain.persistence.ProductHierarchy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class I0160Parser {

    public List<ProductHierarchy> parse(final I0160Message i0160Message) {
        final List<ProductHierarchy> productHierarchyList = new ArrayList<>();
        //TODO - this is just a dummy parser - need to write implementation logic need some java8 functional stuff to relate the child nodes to their parents


        return productHierarchyList;
    }

}
