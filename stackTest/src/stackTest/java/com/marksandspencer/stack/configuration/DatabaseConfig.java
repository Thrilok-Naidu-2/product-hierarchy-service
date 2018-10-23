package com.marksandspencer.stack.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.annotation.PostConstruct;

@Configuration("DatabaseConfig")
@EnableSpringDataWebSupport
@ComponentScan
@EnableWebMvc
public class DatabaseConfig {

    @Value("${spring.data.mongodb.host}")
    private String host;

    /*@NotNull
    @Value("${spring.data.mongodb.port}")
    private int port;*/

    @Value("${spring.data.mongodb.database}")
    private String database;

    @Value("${spring.data.mongodb.username:}")
    private String username;

    @Value("${spring.data.mongodb.password:}")
    private String password;

    @Value("${spring.data.mongodb.replicaSet:}")
    private String replicaSet;

    @Value("${spring.data.mongodb.authentication-database")
    private String authentication;

    public String getUri() {
        return uri;
    }

    private String uri;

    public void setUri(final String uri) {
        this.uri = uri;
    }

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

    public String getHost() {
        return host;
    }

    public void setHost(final String host) {
        this.host = host;
    }

  /*  public int getPort() {
        return port;
    }*/

   /* public void setPort(final int port) {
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

    public String getAuthentication() {
        return authentication;
    }

    public void setAuthentication(String authentication) {
        this.authentication = authentication;
    }
}
