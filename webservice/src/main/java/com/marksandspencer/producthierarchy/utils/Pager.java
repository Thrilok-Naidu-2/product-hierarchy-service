package com.marksandspencer.producthierarchy.utils;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.springframework.util.Assert.notNull;

public class Pager {

    public static <T> Page<T> createPage(List<T> sourceList, Pageable pageable) {
        notNull(sourceList);
        notNull(pageable);

        int totalElements = sourceList.size();

        List<T> slice = slice(sourceList, pageable);

        Page<T> page = new PageImpl<>(slice, pageable, totalElements);

        return page;
    }

    public static <T> List<T> slice(List<T> sourceList, Pageable pageable) {
        notNull(sourceList);
        notNull(pageable);

        int pageNumber = pageable.getPageNumber();
        int pageSize = pageable.getPageSize();
        int totalElements = sourceList.size();

        int upperLimit = (pageNumber + 1) * pageSize;
        int lowerLimit = upperLimit - pageSize;

        int lowerIndex = 0;
        int upperIndex = 0;

        if (lowerLimit <  totalElements && totalElements <= upperLimit) {
            lowerIndex = lowerLimit;
            upperIndex = totalElements;
        } else if (upperLimit < totalElements) {
            lowerIndex = lowerLimit;
            upperIndex = upperLimit;
        }

        List<T> slice = sourceList.subList(lowerIndex, upperIndex);

        return slice;
    }

}
