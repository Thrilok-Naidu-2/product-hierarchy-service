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
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import io.prometheus.client.spring.boot.SpringBootMetricsCollector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.endpoint.PublicMetrics;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.util.Collection;

@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
@Configuration
public class ApplicationConfig extends WebMvcConfigurerAdapter {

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
                                .maxConnectionIdleTime(maxConnectionIdleTimeInMs));
    }

    @Bean
    @Profile("!test")
    public MongoClient mongoClient(final DatabaseConfig databaseConfig, final SecurityConfig securityConfig) {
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
		return new ValidationJsonUtils("resource:/contract/raml/responses/get-node-characteristics.schema.json");
	}
}
