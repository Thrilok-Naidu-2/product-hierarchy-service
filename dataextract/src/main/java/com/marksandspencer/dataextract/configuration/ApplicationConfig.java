package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.utils.logging.LoggingFilter;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.exporter.MetricsServlet;
import io.prometheus.client.hotspot.DefaultExports;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class ApplicationConfig {

	@Value("${producthierarchy.uuid.key:x-transaction-id}")
	private String appUuidKey;


	@Bean
	public FilterRegistrationBean filterBean() {
		final FilterRegistrationBean filterRegBean = new FilterRegistrationBean();
		filterRegBean.setFilter(new LoggingFilter(appUuidKey));
		filterRegBean.addUrlPatterns("/api/producthierarchy/v1/*");
		filterRegBean.setEnabled(Boolean.TRUE);
		filterRegBean.setName("Requestloggingfilter");
		return filterRegBean;
	}

	@Bean
	public CollectorRegistry collectorRegistry() {
		return CollectorRegistry.defaultRegistry;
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
}
