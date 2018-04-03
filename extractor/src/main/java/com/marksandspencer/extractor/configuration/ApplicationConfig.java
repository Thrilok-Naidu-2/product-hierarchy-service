package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.LookupRepositoryWrapper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;

import com.marksandspencer.utils.middleware.cache.LookupTableCache;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.middleware.service.DeptDescTranslationService;
import com.marksandspencer.utils.middleware.service.impl.DefaultTaxCodeServiceImpl;
import com.marksandspencer.utils.middleware.service.impl.DeptDescTranslationServiceImpl;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.mongodb.MongoClientOptions;

import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
@ComponentScan(value = {"com.marksandspencer.utils"})
public class ApplicationConfig  extends WebMvcConfigurerAdapter {

    @Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
    private int maxConnectionIdleTimeInMs;

    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).maxConnectionIdleTime(maxConnectionIdleTimeInMs).build();
        }
    }

    /*@Bean
    public LookupTableCache taxCodeCache(LookupRepositoryWrapper taxCodeRepository) {
        return new LookupTableCache(taxCodeRepository);
    }

    @Bean
    public DeptDescTranslationService deptDescTranslationService(LookupRepositoryWrapper taxCodeRepository, LookupTableCache taxCodeCache) {
        return new DeptDescTranslationServiceImpl(taxCodeRepository, taxCodeCache);
    }*/

    @Bean
    CommonUtils commonUtils() {
        return new CommonUtils();
    }
    
    @Bean
    I0160Parser parser(@Value("${producthierarchy.hierarchyMaxLevel}") final Integer hierarchyMaxLevel,
                        @Value("${producthierarchy.hierarchyMinLevel}" ) final Integer hierarchyMinLevel,
                       CommonUtils commonUtils, DeptDescTranslationService deptDescTranslationService
                       ) {
        return new I0160Parser(hierarchyMinLevel, hierarchyMaxLevel, commonUtils);
    }


    @Bean
    SpringBootMetricsCollector springBootMetricsCollector(final Collection<PublicMetrics> publicMetrics) {
        final SpringBootMetricsCollector springBootMetricsCollector = new SpringBootMetricsCollector(publicMetrics);
        springBootMetricsCollector.register();
        return springBootMetricsCollector;
    }


    /**
     * Servlet registration bean.
     *
     * @return the servlet registration bean
     */
    @Bean
    ServletRegistrationBean servletRegistrationBean() {
        DefaultExports.initialize();
        return new ServletRegistrationBean(new MetricsServlet(), "/metrics");
    }

    @Bean
    ValidationJsonUtils validationJsonUtils() {
        return new ValidationJsonUtils("resource:/contract/raml/responses/node-data.schema.json");
    }
}
