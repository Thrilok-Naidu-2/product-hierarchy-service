package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.LookupRepositoryWrapper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.middleware.cache.LookupTableCache;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.middleware.service.impl.DefaultTaxCodeServiceImpl;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import nl.altindag.ssl.SSLFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.net.ssl.SSLContext;
import java.nio.file.Paths;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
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
                        .applicationName("productHierarchy-service-extractor-chars-test")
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
                                .applicationName("productHierarchy-service-extractor-chars")
                                .maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
        return new MongoClient(mongoClientURI(databaseConfig));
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

    @Bean
    public SSLContext sslContext() throws Exception {
        String keystorePath = System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH");
        String keystorePassword = System.getenv("JAVAX_NET_SSL_KEYSTOREPASSWORD");
        String truststorePath = System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH");
        String truststorePassword = System.getenv("JAVAX_NET_SSL_TRUSTSTOREPASSWORD");
        var sslFactorBuilder = SSLFactory.builder();
        if (StringUtils.isNotBlank(keystorePath) && StringUtils.isNotBlank(keystorePassword)) {
            sslFactorBuilder.withIdentityMaterial(Paths.get(keystorePath), keystorePassword.toCharArray(), "jks");
        }
        sslFactorBuilder.withDefaultTrustMaterial();
        if (StringUtils.isNotBlank(truststorePath) && StringUtils.isNotBlank(truststorePassword)) {
            sslFactorBuilder.withTrustMaterial(Paths.get(truststorePath), truststorePassword.toCharArray(), "jks");
        }
        sslFactorBuilder.withProtocols("TLSv1.2");
        return sslFactorBuilder.build().getSslContext();
    }
}
