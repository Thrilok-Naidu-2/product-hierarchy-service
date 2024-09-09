package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.domain.mq.I0160Message;
import com.marksandspencer.extractor.parser.I0160Parser;
import com.marksandspencer.extractor.repository.LookupRepositoryWrapper;
import com.marksandspencer.utils.json.util.ValidationJsonUtils;
import com.marksandspencer.utils.middleware.cache.LookupTableCache;
import com.marksandspencer.utils.middleware.service.DefaultTaxCodeService;
import com.marksandspencer.utils.middleware.service.impl.DefaultTaxCodeServiceImpl;
import com.marksandspencer.utils.xstream.CommonUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;
import nl.altindag.ssl.SSLFactory;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

import java.nio.file.Paths;
import javax.net.ssl.SSLContext;

@EnableMongoAuditing
@Configuration
//@EnableMongoRepositories(basePackages = "com.marksandspencer.extractor.repository")
//@ComponentScan(value = {"com.marksandspencer.utils"}, excludeFilters = @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com.marksandspencer.utils.serverless.*"))
public class ApplicationConfig {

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


    @Bean
    public XStream i0160Message() {
        XStream xStream = XStreamFactory.buildXStream(I0160Message.class);
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0160Message.class});
        return xStream;
    }
}