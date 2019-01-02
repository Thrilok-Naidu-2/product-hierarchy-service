package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoClientURI;
import com.thoughtworks.xstream.XStream;
import io.prometheus.client.CollectorRegistry;
import org.springframework.beans.factory.annotation.Value;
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
@Configuration
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
@ComponentScan(value = {"com.marksandspencer.utils", "com.marksandspencer.extractor"})
public class ApplicationConfig implements WebMvcConfigurer {

	/**
	 * This is used in the ProductHierarchy persistence class when setting the name of the collection in the database.
	 */
	@Value("${spring.data.mongodb.productHierarchyCollectionName}")
	private String productHierarchyCollectionName;

	@Value("${spring.data.mongodb.maxConnectionIdleTimeInMs}")
	private int maxConnectionIdleTimeInMs;

	@Value("${security.azureConn:false}")
	boolean azureConn;

	@Bean
	@Profile("!acceptanceTest")
	public MongoClientURI mongoClientURI(final DatabaseConfig databaseConfig) {
		return new MongoClientURI(databaseConfig.getUri(),
			MongoClientOptions
				.builder()
				.sslEnabled(azureConn)
				.applicationName("product-hierarchy-data-integrity-extractor")
				.maxConnectionIdleTime(maxConnectionIdleTimeInMs));
	}

	@Bean
	@Profile("!acceptanceTest")
	public MongoClient mongoClient(final DatabaseConfig databaseConfig) {
		return new MongoClient(mongoClientURI(databaseConfig));
	}


	@Bean
	@Profile("acceptanceTest")
	public MongoClientOptions mongoClientOptions() {
		return MongoClientOptions
			.builder()
			.sslEnabled(azureConn)
			.applicationName("product-hierarchy-data-integrity-extractor-test")
			.maxConnectionIdleTime(maxConnectionIdleTimeInMs)
			.build();
	}

	public String getProductHierarchyCollectionName() {
		return productHierarchyCollectionName;
	}

	public void setProductHierarchyCollectionName(final String productHierarchyCollectionName) {
		this.productHierarchyCollectionName = productHierarchyCollectionName;
	}

	@Bean
	public XStream i0882XStream() {
		return XStreamFactory.buildXStream(I0882Message.class);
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
		return new ValidationJsonUtils("resource:data-integrity.schema.json");
	}
}
