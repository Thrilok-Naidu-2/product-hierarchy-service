package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.LookupRepositoryWrapper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.middleware.cache.LookupTableCache;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.middleware.service.impl.DefaultTaxCodeServiceImpl;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
public class ApplicationConfig implements WebMvcConfigurer {

    @Bean
    public MongoClientSettings mongoClientSettings(final DatabaseConfig databaseConfig) {
        return MongoClientSettings
                .builder().applyConnectionString(new ConnectionString(databaseConfig.getUri()))
                .applyToSslSettings(builder -> builder.enabled(databaseConfig.isAzureConn()))
                .applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(
                        databaseConfig.getMaxConnectionIdleTimeInMs(), MILLISECONDS))
                .build();
    }

    @Bean
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return MongoClients.create(mongoClientSettings(databaseConfig));
    }

    @Bean
    public CommonUtils commonUtils() {
        return new CommonUtils();
    }

    @Bean
    public LookupTableCache taxCodeCache(LookupRepositoryWrapper taxCodeRepository) {
        return new LookupTableCache(taxCodeRepository);
    }

    @Bean
    public DefaultTaxCodeService taxCodeService(LookupRepositoryWrapper taxCodeRepository, LookupTableCache taxCodeCache) {
        return new DefaultTaxCodeServiceImpl(taxCodeRepository, taxCodeCache);
    }

    @Bean
    public I0160Parser i0160Parser(CommonUtils commonUtils) {
        return new I0160Parser(commonUtils);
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
        return new ValidationJsonUtils("resource:/contract/raml/responses/get-node-characteristics.schema.json");
    }
}