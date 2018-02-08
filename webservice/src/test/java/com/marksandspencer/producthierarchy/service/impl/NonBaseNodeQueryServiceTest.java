package com.marksandspencer.producthierarchy.service.impl;

import com.marksandspencer.producthierarchy.cache.ProductHierarchyCache;
import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class NonBaseNodeQueryServiceTest {

    private static final HierarchyLevel[] HIERARCHY_LEVELS = HierarchyLevel.values();

    private static final int NUM_OF_LEVELS = HIERARCHY_LEVELS.length;

    private static final int CHILD_LEVEL = NUM_OF_LEVELS - 1;

    private static final int PARENT_LEVEL = 1;

    private static final int TEST_TREE_BREADTH = 2;

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final int NUM_OF_CHILDREN = PAGE_SIZE + 1;

    private static final List<String> INVALID_NODE_VALUES = Arrays.asList("INVALID_NODE1", "INVALID_NODE2");

    private List<ProductHierarchyNode> pagedNodes;

    private Page<ProductHierarchyNode> defaultNodePaged;

    private Page<ProductHierarchyNode> emptyPage = new PageImpl<>(emptyList());

    private NodeWithParent defaultNodeWithParent;

    private List<NodeWithParent> defaultNodesWithParent = new ArrayList<>();

    private NodeWithChildren defaultNodeWithChildren;

    private NodeWithChildren firstRecordWithoutChildren;

    private PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private PageRequest outOfRangePageRequest = new PageRequest(2, NUM_OF_CHILDREN);

    private PageRequest firstRecordOnlyPageRequest = new PageRequest(0, 1);

    private List<ProductHierarchyNode> testNodes;

    private ProductHierarchyNode defaultNode;

    private List<ProductHierarchyNode> defaultNodes = new ArrayList<>();

    @Mock
    private ProductHierarchyRepository productHierarchyRepository;

    @Mock
    private ProductHierarchyCache productHierarchyCache;

    @InjectMocks
    public NonBaseNodeQueryService baseNodeQueryService;

    @Before
    public void setup() {
        initTestData();
    }

    @Test
    public void shouldGetNodeWithParentAtLevel() {
        String childValue = getDefaultChildValue(CHILD_LEVEL);
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(childValue, childLevelCode, parentLevelCode, firstRecordOnlyPageRequest)).thenReturn(defaultNodePaged);

        NodeWithParent nodeWithParent = baseNodeQueryService.getNodeWithParentAtLevel(childValue, childLevelCode, parentLevelCode);

        assertThat(nodeWithParent, equalTo(defaultNodeWithParent));
    }

    @Test
    public void shouldGetNodesWithParentForNodeList() {
        List<String> childValues = getDefaultBaseValues();
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findNodesHaveGivenParentsAndOtherParentAtLevel(childValues, childLevelCode, parentLevelCode)).thenReturn(defaultNodes);

        List<NodeWithParent> nodeWithParents = baseNodeQueryService.getNodesWithParentAtLevel(childValues, childLevelCode, parentLevelCode);

        assertThat(nodeWithParents, equalTo(defaultNodesWithParent));
    }

    @Test
    public void shouldGetNodesWithParentForNodeListOnlyMatchingValidChildNodes() {
        List<String> childValues = getDefaultBaseValues();
        List<String> updatedChildValues = new ArrayList<>(childValues);
        updatedChildValues.addAll(INVALID_NODE_VALUES);
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findNodesHaveGivenParentsAndOtherParentAtLevel(updatedChildValues, childLevelCode, parentLevelCode)).thenReturn(defaultNodes);

        List<NodeWithParent> nodeWithParents = baseNodeQueryService.getNodesWithParentAtLevel(updatedChildValues, childLevelCode, parentLevelCode);

        assertThat(nodeWithParents, equalTo(defaultNodesWithParent));
        assertThat(nodeWithParents, hasSize(defaultNodes.size()));
    }

    @Test(expected = NoNodeFoundException.class)
    public void shouldGetExceptionIfNodeWithParentNotFound() {
        String childValue = getDefaultChildValue(CHILD_LEVEL);
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(childValue, childLevelCode, parentLevelCode, firstRecordOnlyPageRequest)).thenReturn(emptyPage);

        baseNodeQueryService.getNodeWithParentAtLevel(childValue, childLevelCode, parentLevelCode);
    }

    @Test
    public void shouldGetEmptyListIfNodesWithParentForNodeListNotFound() {
        List<String> childValues = getDefaultBaseValues();

        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findNodesHaveGivenParentsAndOtherParentAtLevel(childValues, childLevelCode, parentLevelCode)).thenReturn(new ArrayList<>());
        List<NodeWithParent> nodesWithParent = baseNodeQueryService.getNodesWithParentAtLevel(childValues, childLevelCode, parentLevelCode);
        assertThat(nodesWithParent, hasSize(0));
    }

    @Test
    public void shouldGetNodeWithChildrenAtLevel() {
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentValue = getDefaultParentValue(PARENT_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        //Using cache as a temporary workaround
//        when(productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(parentValue, parentLevelCode, childLevelCode)).thenReturn(testNodes);
        when(productHierarchyCache.getAllNodes()).thenReturn(testNodes);

        NodeWithChildren nodeWithChildren = baseNodeQueryService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, defaultPageRequest);

        assertThat(nodeWithChildren, equalTo(defaultNodeWithChildren));
    }

    @Test
    public void shouldGetNodeWithNoChildrenIfPageOutOfRange() {
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentValue = getDefaultParentValue(PARENT_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        //Using cache as a temporary workaround
//        when(productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(parentValue, parentLevelCode, childLevelCode)).thenReturn(testNodes);
        when(productHierarchyCache.getAllNodes()).thenReturn(testNodes);

        NodeWithChildren nodeWithChildren = baseNodeQueryService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, outOfRangePageRequest);

        assertThat(nodeWithChildren, equalTo(firstRecordWithoutChildren));
    }

    @Test(expected = NoNodeFoundException.class)
    public void shouldGetExceptionIfNoChildrenFound() {
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentValue = getDefaultParentValue(PARENT_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        //Using cache as a temporary workaround
//        when(productHierarchyRepository.findNodesHaveGivenParentAndOtherParentAtLevel(parentValue, parentLevelCode, childLevelCode)).thenReturn(emptyList());
        when(productHierarchyCache.getAllNodes()).thenReturn(emptyList());

        baseNodeQueryService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, defaultPageRequest);
    }

    private void initTestData() {

        List<ProductHierarchyNode> allNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);

        testNodes = new ArrayList<>(NUM_OF_CHILDREN);
        for (int index = 0; index < NUM_OF_CHILDREN; index++) {
            testNodes.add(allNodes.get(index * (TEST_TREE_BREADTH + 1)));
        }

        defaultNode = testNodes.get(0);

        defaultNodes.add(testNodes.get(0));
        defaultNodes.add(testNodes.get(1));

        defaultNodeWithParent = new NodeWithParent(defaultNode.getParents().get(parentIndex(CHILD_LEVEL)), defaultNode.getParents().get(parentIndex(PARENT_LEVEL)));

        defaultNodesWithParent.add(new NodeWithParent(defaultNodes.get(0).getParents().get(parentIndex(CHILD_LEVEL)), defaultNode.getParents().get(parentIndex(PARENT_LEVEL))));
        defaultNodesWithParent.add(new NodeWithParent(defaultNodes.get(1).getParents().get(parentIndex(CHILD_LEVEL)), defaultNode.getParents().get(parentIndex(PARENT_LEVEL))));


        pagedNodes = testNodes.subList(0, PAGE_SIZE);

        defaultNodePaged = new PageImpl(asList(defaultNode), defaultPageRequest, NUM_OF_CHILDREN);

        List<NodeData> childrenData = pagedNodes.stream().map(pn -> pn.getParents().get(parentIndex(CHILD_LEVEL))).collect(toList());

        Page<NodeData> pagedChildrenData = new PageImpl(childrenData, defaultPageRequest, NUM_OF_CHILDREN);

        defaultNodeWithChildren = new NodeWithChildren(defaultNode.getParents().get(parentIndex(PARENT_LEVEL)), pagedChildrenData);

        firstRecordWithoutChildren = new NodeWithChildren(defaultNode.getParents().get(parentIndex(PARENT_LEVEL)), new PageImpl(emptyList(), outOfRangePageRequest, NUM_OF_CHILDREN));
    }

    private int parentIndex(int level) {
        return NUM_OF_LEVELS - level - 1;
    }

    private String getDefaultChildValue(int level) {
        return defaultNode.getParents().get(parentIndex(level)).getValue();
    }

    private String getDefaultParentValue(int level) {
        return defaultNode.getParents().get(parentIndex(level)).getValue();
    }

    private String getLevelCode(int level) {
        return HIERARCHY_LEVELS[level - 1].getCode();
    }

    private List<String> getDefaultBaseValues() {
        return Arrays.asList(defaultNodes.get(0).getValue(), defaultNodes.get(1).getValue());
    }

}