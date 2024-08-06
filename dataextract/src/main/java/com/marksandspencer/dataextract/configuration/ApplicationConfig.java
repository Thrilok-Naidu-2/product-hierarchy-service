package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.utils.logging.LoggingFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ApplicationConfig {

    @Value("${producthierarchy.uuid.key:x-transaction-id}")
    private String appUuidKey;

    @Value("${spring.data.mongodb.dataExtractStatusCollectionName}")
    private String dataExtractStatusCollectionName;

    @Bean
    public FilterRegistrationBean filterBean() {
        final FilterRegistrationBean<LoggingFilter> filterRegBean = new FilterRegistrationBean();
        filterRegBean.setFilter(new LoggingFilter(appUuidKey, false));
        filterRegBean.addUrlPatterns("/api/producthierarchy/v1/*");
        filterRegBean.setEnabled(Boolean.TRUE);
        filterRegBean.setName("Requestloggingfilter");
        return filterRegBean;
    }

    public String getDataExtractStatusCollectionName() {
        return dataExtractStatusCollectionName;
    }


}
