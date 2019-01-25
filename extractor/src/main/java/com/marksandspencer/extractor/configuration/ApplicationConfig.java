package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.middleware.service.DeptDescTranslationService;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@ComponentScan(value = {"com.marksandspencer.utils"})
public class ApplicationConfig implements WebMvcConfigurer {

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Value("${security.azureConn:false}")
    boolean azureConn;

    @Bean
    @Profile("test")
    public MongoClientOptions mongoClientOptions() {
        return MongoClientOptions
                .builder()
                .sslEnabled(azureConn)
                .applicationName("productHierarchy-service-extractor-test")
                .maxConnectionIdleTime(maxConnectionIdleTimeInMs)
                .build();
    }

    @Bean
    @Profile("!test")
    public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
        return new MongoClientURI(databaseConfig.getUri(),
                        MongoClientOptions
                                .builder()
                                .sslEnabled(azureConn)
                                .applicationName("productHierarchy-service-extractor")
                                .maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientURI(databaseConfig));
    }

    @Bean
    CommonUtils commonUtils() {
        return new CommonUtils();
    }

    @Bean
    I0160Parser parser(@Value("${producthierarchy.hierarchyMaxLevel}") final Integer hierarchyMaxLevel,

                        @Value("${producthierarchy.hierarchyMinLevel}" ) final Integer hierarchyMinLevel,
                       CommonUtils commonUtils, DeptDescTranslationService deptDescTranslationService
                       ) {
        return new I0160Parser(hierarchyMinLevel, hierarchyMaxLevel, commonUtils, deptDescTranslationService);
    }

    @Bean
    public CollectorRegistry collectorRegistry() {
        return CollectorRegistry.defaultRegistry;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST");
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/node-data.schema.json");
    }

    @Bean
    ServletRegistrationBean servletRegistrationBean() {
        DefaultExports.initialize();
        return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
    }
}
