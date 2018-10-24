package com.marksandspencer.producthierarchy.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;

@Configuration("DatabaseConfig")
@ConfigurationProperties(prefix = "spring.data.mongodb")
public class DatabaseConfig {
    @Value("${spring.data.mongodb.protocol}")
    private String protocol;

    @Value("${spring.data.mongodb.host}")
    private String host;

    /*@NotNull
    private int port;*/

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username:}")
    private String username;

    @Value("${spring.data.mongodb.password:}")
    private String password;

    @Value("${spring.data.mongodb.replicaSet:}")
    private String replicaSet;

    private String uri;

    @PostConstruct
    public void generateMongoUri() throws Exception {
        if (this.host.contains("localhost")) {
            this.uri = "mongodb://" + getHost();
        } else {
            this.uri = "mongodb://"
                    + getUsername() + ":"
                    + getPassword() + "@"
                    + getHost() + "/?replicaSet="
                    + getReplicaSet();
        }
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(final String protocol) {
        this.protocol = protocol;
    }

    public String getHost() {
        return host;
    }

    public void setHost(final String host) {
        this.host = host;
    }

    /*public int getPort() {
        return port;
    }

    public void setPort(final int port) {
        this.port = port;
    }*/

    public String getDatabase() {
        return database;
    }

    public void setDatabase(final String database) {
        this.database = database;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public String getReplicaSet() {
        return replicaSet;
    }

    public void setReplicaSet(String replicaSet) {
        this.replicaSet = replicaSet;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

}
