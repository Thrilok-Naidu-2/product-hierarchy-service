package com.marksandspencer.producthierarchy;

import com.marksandspencer.producthierarchy.configuration.SecurityConfig;
import com.marksandspencer.producthierarchy.repository.ProductHierarchyCharacteristicsRepository;
import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

    @Autowired
    private ProductHierarchyCharacteristicsRepository productHierarchyCharacteristicsRepository;

    @Autowired
    private SecurityConfig securityConfig;

    @Before
    public void setup() {
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());

    }

    @After
    public void tearDown() {
        deleteTestFixture();
    }

    @Ignore
    @Test
    public void shouldGetCharacteristicsForNode() {

    }

    private void buildTestFixture() {
     //   testNode = ProductHierarchyFactory.createDefaultTestItemWithDepartment();
    //    productHierarchyCharacteristicsRepository.save(testNode);
    }

    private void deleteTestFixture() {
      //  productHierarchyCharacteristicsRepository.delete(testNode);
    }
}
