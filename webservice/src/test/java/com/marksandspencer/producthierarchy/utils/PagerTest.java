package com.marksandspencer.producthierarchy.utils;

import org.junit.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PagerTest {

    private static final List<Integer> sourceList = asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20);

    @Test
    public void slice() {
        sliceAndAssert(0, 3, emptyList(), asList());

        sliceAndAssert(0, 3, sourceList, asList(1, 2, 3));
        sliceAndAssert(1, 3, sourceList, asList(4, 5, 6));
        sliceAndAssert(6, 3, sourceList, asList(19, 20));
        sliceAndAssert(7, 3, sourceList, asList());

        sliceAndAssert(1, 4, sourceList, asList(5, 6, 7, 8));
        sliceAndAssert(4, 4, sourceList, asList(17, 18, 19, 20));
        sliceAndAssert(5, 4, sourceList, asList());
    }

    private void sliceAndAssert(int page, int size, List<Integer> sourceList, List<Integer> expected) {
        Pageable pageable = new PageRequest(page, size);

        List<Integer> slice = Pager.slice(sourceList, pageable);

        assertEquals(expected, slice);
    }

    @Test
    public void createPageFirst() {
        Pageable pageable = new PageRequest(0, 3);

        Page<Integer> page = Pager.createPage(sourceList, pageable);

        assertEquals(20, page.getTotalElements());
        assertEquals(7, page.getTotalPages());
        assertEquals(0, page.getNumber());
        assertEquals(3, page.getSize());
        assertEquals(3, page.getNumberOfElements());
        assertTrue(page.isFirst());
        assertFalse(page.isLast());
        assertEquals(asList(1, 2, 3), page.getContent());
    }

    @Test
    public void createPageMiddle() {
        Pageable pageable = new PageRequest(1, 3);

        Page<Integer> page = Pager.createPage(sourceList, pageable);

        assertEquals(20, page.getTotalElements());
        assertEquals(7, page.getTotalPages());
        assertEquals(1, page.getNumber());
        assertEquals(3, page.getSize());
        assertEquals(3, page.getNumberOfElements());
        assertFalse(page.isFirst());
        assertFalse(page.isLast());
        assertEquals(asList(4, 5, 6), page.getContent());
    }

    @Test
    public void createPageLast() {
        Pageable pageable = new PageRequest(6, 3);

        Page<Integer> page = Pager.createPage(sourceList, pageable);

        assertEquals(20, page.getTotalElements());
        assertEquals(7, page.getTotalPages());
        assertEquals(6, page.getNumber());
        assertEquals(3, page.getSize());
        assertEquals(2, page.getNumberOfElements());
        assertFalse(page.isFirst());
        assertTrue(page.isLast());
        assertEquals(asList(19, 20), page.getContent());
    }

    @Test
    public void createPageOutOfRange() {
        Pageable pageable = new PageRequest(7, 3);

        Page<Integer> page = Pager.createPage(sourceList, pageable);

        assertEquals(20, page.getTotalElements());
        assertEquals(7, page.getTotalPages());
        assertEquals(7, page.getNumber());
        assertEquals(3, page.getSize());
        assertEquals(0, page.getNumberOfElements());
        assertFalse(page.isFirst());
        assertTrue(page.isLast());
        assertEquals(asList(), page.getContent());
    }

}