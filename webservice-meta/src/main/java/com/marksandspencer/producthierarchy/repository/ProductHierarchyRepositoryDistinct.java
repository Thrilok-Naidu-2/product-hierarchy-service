package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.wrappers.response.SourceTransactionIds;

import java.time.LocalDate;
import java.util.List;

public interface ProductHierarchyRepositoryDistinct {
    List<SourceTransactionIds> findSourceTransactionIdsBetweenDates(LocalDate dateFrom, LocalDate dateTo);
}

