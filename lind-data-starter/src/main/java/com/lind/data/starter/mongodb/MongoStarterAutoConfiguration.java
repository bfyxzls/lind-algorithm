package com.lind.data.starter.mongodb;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.data.mongodb.core.MongoTemplate")
@ConditionalOnProperty(prefix = "lind.data.mongo", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import(MongoStarterAutoConfiguration.MongoBeans.class)
public class MongoStarterAutoConfiguration {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.springframework.data.mongodb.core.MongoTemplate")
	@ConditionalOnBean(MongoTemplate.class)
	static class MongoBeans {

		@Bean
		@ConditionalOnMissingBean
		LindSpringMongo lindSpringMongo(MongoTemplate mongoTemplate) {
			return new LindSpringMongo(mongoTemplate);
		}

	}

}