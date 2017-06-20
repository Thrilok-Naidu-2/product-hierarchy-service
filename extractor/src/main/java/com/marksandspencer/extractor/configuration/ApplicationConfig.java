package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.parser.I0160Parser;
import com.mongodb.MongoClientOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

@EnableWebMvc
@EnableCaching
@Configuration
public class ApplicationConfig  extends WebMvcConfigurerAdapter {


    @Bean
    public MongoClientOptions mongoClientOptions(final SecurityConfig securityConfig) {
        if (securityConfig.getAzureConn()) {
            return MongoClientOptions.builder().sslEnabled(true).build();
        } else {
            return MongoClientOptions.builder().sslEnabled(false).build();
        }
    }

    @Bean
    I0160Parser parser(@Value("${producthierarchy.hierarchyMaxLevel}") final Integer hierarchyMaxLevel,
                        @Value("${producthierarchy.hierarchyMinLevel}" ) final Integer hierarchyMinLevel) {
        return new I0160Parser(hierarchyMinLevel, hierarchyMaxLevel);
    }


}
