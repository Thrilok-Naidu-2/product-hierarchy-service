package com.marksandspencer.extractor.configuration;

import com.marksandspencer.extractor.kafka.Listener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

@Configuration
@EnableKafka
public class KafkaConfig {

	@Bean
	public Listener listener() {
		return new Listener();
	}
}
