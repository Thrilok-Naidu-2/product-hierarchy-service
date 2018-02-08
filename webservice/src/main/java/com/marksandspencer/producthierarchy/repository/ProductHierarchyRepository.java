package com.marksandspencer.producthierarchy.repository;

import com.marksandspencer.producthierarchy.domain.ProductHierarchyNode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductHierarchyRepository extends MongoRepository<ProductHierarchyNode, String> {

    String QUERY_FIND_NODES_HAVE_GIVEN_PARENT_AND_OTHER_PARENT_AT_LEVEL = "{$and : [{parents : {$elemMatch : {value : ?0, level : ?1}}}, {parents : {$elemMatch : {level : ?2}}}]}";

    String QUERY_FIND_NODES_HAVE_GIVEN_PARENTS_AND_OTHER_PARENT_AT_LEVEL = "{$and : [{parents : {$elemMatch : {value : {$in : ?0}, level : ?1}}}, {parents : {$elemMatch : {level : ?2}}}]}";

    @Query(value = "{_id : ?0, level: ?1, parents : {$elemMatch : {level : ?2}}}")
    ProductHierarchyNode findByValueAndLevelAndParentsLevel(String value, String level, String parentLevel);

    @Query(value = "{_id : {$in : ?0}, level: ?1, parents : {$elemMatch : {level : ?2}}}")
    List<ProductHierarchyNode> findByValuesAndLevelAndParentsLevel(List<String> values, String level, String parentLevel);

    @Query(value = "{'level': ?0, parents : {$elemMatch : {'value' : ?1, 'level' : ?2}}}")
    Page<ProductHierarchyNode> findByLevelAndParentsValueAndParentsLevel(String nodeLevel, String parentNodeValue, String parentNodeLevel, Pageable pageable);

    @Query(value = QUERY_FIND_NODES_HAVE_GIVEN_PARENT_AND_OTHER_PARENT_AT_LEVEL)
    Page<ProductHierarchyNode> findNodesHaveGivenParentAndOtherParentAtLevel(String givenParentNodeValue, String givenParentNodeLevel, String otherParentNodeLevel, Pageable pageable);

    @Query(value = QUERY_FIND_NODES_HAVE_GIVEN_PARENT_AND_OTHER_PARENT_AT_LEVEL)
    List<ProductHierarchyNode> findNodesHaveGivenParentAndOtherParentAtLevel(String givenParentNodeValue, String givenParentNodeLevel, String otherParentNodeLevel);

    @Query(value = QUERY_FIND_NODES_HAVE_GIVEN_PARENTS_AND_OTHER_PARENT_AT_LEVEL)
    List<ProductHierarchyNode> findNodesHaveGivenParentsAndOtherParentAtLevel(List<String> givenParentNodeValues, String givenParentNodeLevel, String otherParentNodeLevel);

}
