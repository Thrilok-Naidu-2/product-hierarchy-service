package com.marksandspencer.producthierarchy.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableWebMvc
@EnableSwagger2
public class SwaggerConfig {

	@Value("${producthierarchy.uuid.key:x-transaction-id}")
	private String appUuidKey;

	/**
	 * Build an api to use for Swagger documentation.
	 *
	 * @return api path built for swagger.
	 */
	@Bean
	public Docket api() {
		return new Docket(DocumentationType.SWAGGER_2)
				.globalOperationParameters(buildParameterList())
				.select()
				.apis(RequestHandlerSelectors.withClassAnnotation(RestController.class))
				.paths(PathSelectors.any())
				.build();
	}

	private List<Parameter> buildParameterList() {
		ParameterBuilder transactionIdHeaderParameter = buildHeaderParameter(appUuidKey, "Transaction Id", false);

		List<Parameter> operationParameters = new ArrayList<>();
		operationParameters.add(transactionIdHeaderParameter.build());
		return operationParameters;
	}

	private ParameterBuilder buildHeaderParameter(final String name, final String description,  final boolean required ) {
		return new ParameterBuilder()
				.name(name)
				.modelRef(new ModelRef("string"))
				.description(description)
				.parameterType("header")
				.required(required);
	}

}
