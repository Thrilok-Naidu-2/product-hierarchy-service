package com.marksandspencer.producthierarchy.service;

import com.marksandspencer.producthierarchy.domain.HierarchyLevel;
import com.marksandspencer.producthierarchy.domain.NodeData;
import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import com.marksandspencer.producthierarchy.domain.response.NodeWithChildren;
import com.marksandspencer.producthierarchy.domain.response.NodeWithParent;
import com.marksandspencer.producthierarchy.exception.NoNodeFoundException;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyRepository;
import com.marksandspencer.producthierarchy.service.impl.ProductHierarchyServiceImpl;
import com.marksandspencer.producthierarchy.testutils.ProductHierarchyTreeFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ProductHierarchyServiceTest {

    private static final HierarchyLevel[] HIERARCHY_LEVELS = HierarchyLevel.values();

    private static final int NUM_OF_LEVELS = HIERARCHY_LEVELS.length;

    private static final int CHILD_LEVEL = NUM_OF_LEVELS;

    private static final int PARENT_LEVEL = 1;

    private static final int TEST_TREE_BREADTH = 2;

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final int NUM_OF_CHILDREN = PAGE_SIZE + 1;

    private static final List<String> INVALID_NODE_VALUES = Arrays.asList("INVALID_NODE1", "INVALID_NODE2");

    private Page<ProductHierarchyNode> defaultPagedNodes;

    private Page<ProductHierarchyNode> firstRecordOnlyPage;

    private Page<ProductHierarchyNode> outOfRangePage;

    private Page<ProductHierarchyNode> emptyPage = new PageImpl<>(emptyList());

    private NodeWithParent defaultNodeWithParent;

    private List<NodeWithParent> defaultNodesWithParent = new ArrayList<>();

    private NodeWithChildren defaultNodeWithChildren;

    private NodeWithChildren firstRecordWithoutChildren;

    private PageRequest defaultPageRequest =  PageRequest.of(PAGE_NO, PAGE_SIZE);

    private PageRequest outOfRangePageRequest = PageRequest.of(2, NUM_OF_CHILDREN);

    private PageRequest firstRecordOnlyPageRequest = PageRequest.of(0, 1);

    private List<ProductHierarchyNode> testNodes;

    private ProductHierarchyNode defaultNode;

    private List<ProductHierarchyNode> defaultNodes = new ArrayList<>();

    private static final int LEVEL_8 = 8;

    private static final String CHILD_NODE_LEVEL_08 = "08";

    @Mock
    private ProductHierarchyRepository productHierarchyRepository;

    @InjectMocks
    public ProductHierarchyServiceImpl productHierarchyService;

    @BeforeEach
    public void setup() {
        initTestData();
    }

    @Test
    public void shouldGetNodeWithParentAtLevel() {
        String childValue = getDefaultBaseValue();
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByValueAndLevelAndParentsLevel(childValue, childLevelCode, parentLevelCode)).thenReturn(defaultNode);

        NodeWithParent nodeWithParent = productHierarchyService.getNodeWithParentAtLevel(childValue, childLevelCode, parentLevelCode);

        assertThat(nodeWithParent, equalTo(defaultNodeWithParent));
    }

    @Test
    public void shouldGetNodesWithParentForNodeList() {
        List<String> childValues = getDefaultBaseValues();
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByValuesAndLevelAndParentsLevel(childValues, childLevelCode, parentLevelCode)).thenReturn(defaultNodes);

        List<NodeWithParent> nodeWithParents = productHierarchyService.getNodesWithParentAtLevel(childValues, childLevelCode, parentLevelCode);

        assertThat(nodeWithParents, equalTo(defaultNodesWithParent));
    }

    @Test
    public void shouldGetNodesWithParentForNodeListOnlyMatchingValidChildNodes() {
        List<String> childValues = getDefaultBaseValues();
        List<String> updatedChildValues = new ArrayList<>(childValues);
        updatedChildValues.addAll(INVALID_NODE_VALUES);
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByValuesAndLevelAndParentsLevel(updatedChildValues, childLevelCode, parentLevelCode)).thenReturn(defaultNodes);

        List<NodeWithParent> nodeWithParents = productHierarchyService.getNodesWithParentAtLevel(updatedChildValues, childLevelCode, parentLevelCode);

        assertThat(nodeWithParents, equalTo(defaultNodesWithParent));
        assertThat(nodeWithParents, hasSize(defaultNodes.size()));
    }

    @Test
    public void shouldGetExceptionIfNodeWithParentNotFound() throws NoNodeFoundException {
        Assertions.assertThrows(NoNodeFoundException.class, () -> {
            String childValue = getDefaultBaseValue();
            String childLevelCode = getLevelCode(CHILD_LEVEL);
            String parentLevelCode = getLevelCode(PARENT_LEVEL);

            when(productHierarchyRepository.findByValueAndLevelAndParentsLevel(childValue, childLevelCode, parentLevelCode)).thenReturn(null);

            productHierarchyService.getNodeWithParentAtLevel(childValue, childLevelCode, parentLevelCode);
        });
    }

    @Test
    public void shouldGetEmptyListIfNodesWithParentForNodeListNotFound() {
        List<String> childValues = getDefaultBaseValues();
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByValuesAndLevelAndParentsLevel(childValues, childLevelCode, parentLevelCode)).thenReturn(new ArrayList<>());

        List<NodeWithParent> nodesWithParent = productHierarchyService.getNodesWithParentAtLevel(childValues, childLevelCode, parentLevelCode);
        assertThat(nodesWithParent, hasSize(0));
    }

    @Test
    public void shouldGetNodeWithChildrenAtLevel() {
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentValue = getDefaultParentValue(PARENT_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childLevelCode, parentValue, parentLevelCode, defaultPageRequest)).thenReturn(defaultPagedNodes);

        NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, defaultPageRequest);

        assertThat(nodeWithChildren, equalTo(defaultNodeWithChildren));
    }

    @Test
    public void shouldGetNodeWithNoChildrenIfPageOutOfRange() {
        String childLevelCode = getLevelCode(CHILD_LEVEL);
        String parentValue = getDefaultParentValue(PARENT_LEVEL);
        String parentLevelCode = getLevelCode(PARENT_LEVEL);

        when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childLevelCode, parentValue, parentLevelCode, outOfRangePageRequest)).thenReturn(outOfRangePage);
        when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childLevelCode, parentValue, parentLevelCode, firstRecordOnlyPageRequest)).thenReturn(firstRecordOnlyPage);

        NodeWithChildren nodeWithChildren = productHierarchyService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, outOfRangePageRequest);

        assertThat(nodeWithChildren, equalTo(firstRecordWithoutChildren));
    }

    @Test
    public void shouldGetExceptionIfNoChildrenFound() throws NoNodeFoundException {
        Assertions.assertThrows(NoNodeFoundException.class, () ->
        {
            String childLevelCode = getLevelCode(CHILD_LEVEL);
            String parentValue = getDefaultParentValue(PARENT_LEVEL);
            String parentLevelCode = getLevelCode(PARENT_LEVEL);

            when(productHierarchyRepository.findByLevelAndParentsValueAndParentsLevel(childLevelCode, parentValue, parentLevelCode, defaultPageRequest)).thenReturn(emptyPage);

            productHierarchyService.getNodeWithChildrenAtLevel(parentValue, parentLevelCode, childLevelCode, defaultPageRequest);
        });
    }

    @Test
    public void shouldGetProductHierarchyListing() {
        Page<ProductHierarchyNode> pagedProductHierarchyData = new PageImpl(testNodes, defaultPageRequest, NUM_OF_CHILDREN);
        when(productHierarchyRepository.findByLevel(CHILD_NODE_LEVEL_08, (Pageable) null)).thenReturn(pagedProductHierarchyData);
        final Page<ProductHierarchyNode> productHierarchyListings = productHierarchyService.getProductHierarchyListing(null);
        Mockito.verify(productHierarchyRepository, times(1)).findByLevel(CHILD_NODE_LEVEL_08, (Pageable) null);
        assertEquals(3, productHierarchyListings.getNumberOfElements());
    }

    private void initTestData() {

        List<ProductHierarchyNode> allNodes = ProductHierarchyTreeFactory.buildFullTree(TEST_TREE_BREADTH);

        testNodes =  buildDefaultNodes(allNodes);

        defaultNode = testNodes.get(0);

        defaultNodes.add(testNodes.get(0));
        defaultNodes.add(testNodes.get(1));

        defaultNodeWithParent = new NodeWithParent(defaultNode, defaultNode.getParents().get(parentIndex(PARENT_LEVEL)));

        defaultNodesWithParent.add(new NodeWithParent(defaultNodes.get(0), defaultNodes.get(0).getParents().get(parentIndex(PARENT_LEVEL))));
        defaultNodesWithParent.add(new NodeWithParent(defaultNodes.get(1), defaultNodes.get(1).getParents().get(parentIndex(PARENT_LEVEL))));

        List<ProductHierarchyNode> pagedNodes = testNodes.subList(0, PAGE_SIZE);

        defaultPagedNodes = new PageImpl(pagedNodes, defaultPageRequest, NUM_OF_CHILDREN);

        outOfRangePage = new PageImpl(emptyList(), outOfRangePageRequest, NUM_OF_CHILDREN);

        firstRecordOnlyPage = new PageImpl(testNodes.subList(0, 1), firstRecordOnlyPageRequest, 1);

        List<NodeData> childrenData = pagedNodes.stream().map(NodeData::new).collect(toList());

        Page<NodeData> pagedChildrenData = new PageImpl(childrenData, defaultPageRequest, NUM_OF_CHILDREN);

        defaultNodeWithChildren = new NodeWithChildren(defaultNode.getParents().get(parentIndex(PARENT_LEVEL)), pagedChildrenData);

        firstRecordWithoutChildren = new NodeWithChildren(defaultNode.getParents().get(parentIndex(PARENT_LEVEL)), new PageImpl(emptyList(), outOfRangePageRequest, NUM_OF_CHILDREN));
    }

    private int parentIndex(int level) {
        return NUM_OF_LEVELS - level - 1;
    }

    private String getDefaultBaseValue() {
        return defaultNode.getValue();
    }

    private List<String> getDefaultBaseValues() {
        return Arrays.asList(defaultNodes.get(0).getValue(), defaultNodes.get(1).getValue());
    }

    private String getDefaultParentValue(int level) {
        return defaultNode.getParents().get(parentIndex(level)).getValue();
    }

    private String getLevelCode(int level) {
        return HIERARCHY_LEVELS[level - 1].getCode();
    }

    private List<ProductHierarchyNode> buildDefaultNodes(List<ProductHierarchyNode>  allNodes) {
        List<ProductHierarchyNode> phTestNodes = new ArrayList<>();
        int index = 0;
        for (int nodeCount = 0 ; nodeCount < NUM_OF_CHILDREN ; index++) {
            if (isBaseLevel(Integer.parseInt(allNodes.get(index).getLevel()))) {
                phTestNodes.add(allNodes.get(index));
                nodeCount++;
            }
        }
        return phTestNodes;
    }

    private boolean isBaseLevel(int level) {
        return level == LEVEL_8;
    }

}