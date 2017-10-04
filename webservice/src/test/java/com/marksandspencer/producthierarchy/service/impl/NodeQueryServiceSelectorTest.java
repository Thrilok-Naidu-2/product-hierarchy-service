package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.BUSINESS_GROUP;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.BUSINESS_UNIT;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.DEPARTMENT;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.DEPARTMENT_GROUP;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.ITEM;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.ORGANISATION;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.RANGE;
import static com.marksandspencer.producthierarchy.domain.HierarchyLevel.SUB_CATEGORY;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class NodeQueryServiceSelectorTest {

    @Mock
    private BaseNodeQueryService baseNodeQueryService;

    @Mock
    private NonBaseNodeQueryService nonBaseNodeQueryService;

    @InjectMocks
    private NodeQueryServiceSelector nodeQueryServiceSelector;

    @Test
    public void getBaseNodeQueryService() {
        assertSelectedServiceIs(ITEM, BaseNodeQueryService.class);
    }

    @Test
    public void getNonBaseNodeQueryService() {
        assertSelectedServiceIsNonBaseNodeService(ORGANISATION);
        assertSelectedServiceIsNonBaseNodeService(BUSINESS_GROUP);
        assertSelectedServiceIsNonBaseNodeService(BUSINESS_UNIT);
        assertSelectedServiceIsNonBaseNodeService(DEPARTMENT_GROUP);
        assertSelectedServiceIsNonBaseNodeService(DEPARTMENT);
        assertSelectedServiceIsNonBaseNodeService(SUB_CATEGORY);
        assertSelectedServiceIsNonBaseNodeService(RANGE);
    }

    private void assertSelectedServiceIsNonBaseNodeService(HierarchyLevel hierarchyLevel) {
        assertSelectedServiceIs(hierarchyLevel, NonBaseNodeQueryService.class);
    }

    private void assertSelectedServiceIs(HierarchyLevel hierarchyLevel, java.lang.Class<?> type) {
        assertThat(nodeQueryServiceSelector.getNodeQueryService(hierarchyLevel.getCode()), instanceOf(type));
    }

}