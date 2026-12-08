package com.lind.data.starter.elasticsearch;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.data.elasticsearch.core.ElasticsearchOperations")
@ConditionalOnProperty(prefix = "lind.data.elasticsearch", name = "enabled", havingValue = "true",
		matchIfMissing = true)
@Import(ElasticsearchStarterAutoConfiguration.ElasticsearchBeans.class)
public class ElasticsearchStarterAutoConfiguration {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.springframework.data.elasticsearch.core.ElasticsearchOperations")
	@ConditionalOnBean(ElasticsearchOperations.class)
	static class ElasticsearchBeans {

		@Bean
		@ConditionalOnMissingBean
		LindSpringElasticsearch lindSpringElasticsearch(ElasticsearchOperations elasticsearchOperations) {
			return new LindSpringElasticsearch(elasticsearchOperations);
		}

	}

}