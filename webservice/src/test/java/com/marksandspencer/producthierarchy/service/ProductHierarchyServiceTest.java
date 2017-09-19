package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;

import static org.codehaus.groovy.runtime.InvokerHelper.asList;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProductHierarchyServiceTest {

    private static final String CHILD_VALUE = "childValue";

    private static final String CHILD_LEVEL = HierarchyLevel.ITEM.getCode();

    private static final String CHILD_DESCRIPTION = "childDescription";

    private static final String PARENT_VALUE = "parentValue";

    private static final String PARENT_LEVEL = HierarchyLevel.DEPARTMENT.getCode();

    private static final String PARENT_DESCRIPTION = "parentDescription";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final int DEFAULT_NUM_OF_CHILDREN = 1;

    private ProductHierarchyNode defaultNode;

    private Page<ProductHierarchyNode> defaultPagedNode;

    private NodeWithParent defaultNodeWithParent;

    private NodeWithChildren defaultNodeWithChildren;

    private PageRequest defaultPageRequest;

    private Page<ProductHierarchyNode> emptyPage = new PageImpl<>(Collections.emptyList());

    @Mock
    private ProductHierarchyRepository productHierarchyRepository;

    @InjectMocks
    public ProductHierarchyServiceImpl productHierarchyService;

    @Before
    public void setup() {
        initTestData();
    }

    @Test
    public void shouldGetNodeWithParentAtLevel() {

        when(productHierarchyRepository.findByValueAndLevelAndParentsLevel(CHILD_VALUE, CHILD_LEVEL, PARENT_LEVEL)).thenReturn(defaultNode);

        final NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(CHILD_VALUE, CHILD_LEVEL, PARENT_LEVEL);

        assertThat(nodeWithParent, equalTo(defaultNodeWithParent));
    }

    @Test(expected = NoNodeFoundException.class)
    public void shouldGetExceptionIfNoParentFound() {

        when(productHierarchyRepository.findByValueAndLevelAndParentsLevel(CHILD_VALUE, CHILD_LEVEL, PARENT_LEVEL)).thenReturn(null);

        productHierarchyService.getNodeWithParentAtLevel(CHILD_VALUE, CHILD_LEVEL, PARENT_LEVEL);
    }

    @Test
    public void shouldGetNodeWithChildrenAtLevel() {

        when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(CHILD_LEVEL, PARENT_VALUE, PARENT_LEVEL, defaultPageRequest)).thenReturn(defaultPagedNode);

        final NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(PARENT_VALUE, PARENT_LEVEL, CHILD_LEVEL, defaultPageRequest);

        assertThat(nodeWithChildren, equalTo(defaultNodeWithChildren));
    }

    @Test(expected = NoNodeFoundException.class)
    public void shouldGetExceptionIfNoChildrenFound() {

        when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(CHILD_LEVEL, PARENT_VALUE, PARENT_LEVEL, defaultPageRequest)).thenReturn(emptyPage);

        productHierarchyService.getNodeWithChildrenAtLevel(PARENT_VALUE, PARENT_LEVEL, CHILD_LEVEL, defaultPageRequest);
    }

    private void initTestData() {

        defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

        final NodeData parent = new NodeData(PARENT_VALUE, PARENT_LEVEL, PARENT_DESCRIPTION);
        defaultNode = new ProductHierarchyNode(CHILD_VALUE, CHILD_LEVEL, CHILD_DESCRIPTION, asList(parent));

        defaultPagedNode = new PageImpl(asList(defaultNode), defaultPageRequest, DEFAULT_NUM_OF_CHILDREN);

        defaultNodeWithParent = new NodeWithParent(defaultNode, defaultNode.getParents().get(0));

        final NodeData childData = new NodeData(defaultNode);

        final Page<NodeData> pagedChildrenData = new PageImpl(asList(childData), defaultPageRequest, DEFAULT_NUM_OF_CHILDREN);

        defaultNodeWithChildren = new NodeWithChildren(defaultNode.getParents().get(0), pagedChildrenData);
    }

}
