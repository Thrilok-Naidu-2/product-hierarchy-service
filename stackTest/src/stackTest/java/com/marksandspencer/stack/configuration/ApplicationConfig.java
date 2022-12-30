package com.marksandspencer.stack.configuration;

import com.marksandspencer.stack.helper.HttpUtils;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import nl.altindag.ssl.SSLFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.net.ssl.SSLContext;
import java.net.URI;
import java.nio.file.Paths;

import static java.util.concurrent.TimeUnit.MILLISECONDS;


@Configuration
@EnableConfigurationProperties
@EnableAutoConfiguration
@EnableMongoRepositories(basePackages = "com.marksandspencer.stack.repository")
@EnableWebMvc
@EnableCaching
@EnableMongoAuditing
public class ApplicationConfig {


    @Value("${spring.data.mongodb.collectionName.nodes}")
    private String nodeCollectionName;

    @Value("${spring.data.mongodb.collectionName.characteristics}")
    private String characteristicsCollectionName;

    @Value("${mq.receive-timeout}")
    private long receiveTimeout;

    @Value("${producthierarchy.endpoint}")
    private String endpoint;

    @Value("${producthierarchy.x-api-key}")
    private String apiKey;

    @Value("${producthierarchy.ssl.keystorePassword}")
    private String keystorePassword;

    @Value("${producthierarchy.ssl.truststorePassword}")
    private String truststorePassword;

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public URI getEndpoint() {
        return URI.create(endpoint);
    }

    public void setApiKey(final String key) {
        this.apiKey = key;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getNodeCollectionName() {
        return nodeCollectionName;
    }

    public void setNodeCollectionName(final String nodeCollectionName) {
        this.nodeCollectionName = nodeCollectionName;
    }

    public String getCharacteristicsCollectionName() {
        return characteristicsCollectionName;
    }

    public void setCharacteristicsCollectionName(final String characteristicsCollectionName) {
        this.characteristicsCollectionName = characteristicsCollectionName;
    }


    @Bean
    public HttpUtils httpUtils() {
        return new HttpUtils();
    }

    @Bean
    public SSLContext sslContext() throws Exception {
        String keystorePath = System.getenv("JAVAX_NET_SSL_KEYSTORE_PATH");
        String truststorePath = System.getenv("JAVAX_NET_SSL_TRUSTSTORE_PATH");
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

}
