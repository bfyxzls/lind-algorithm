package com.lind.data.starter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;

class LindDataMiddlewareExcludeEnvironmentPostProcessorTest {

	private static final String EXCLUDE_KEY = LindDataMiddlewareAutoConfigurationExcludes.EXCLUDE_KEY;

	@Test
	void addsSpringBootExcludesWhenLindMiddlewareDisabled() {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources().addLast(new MapPropertySource("app",
				java.util.Map.of("lind.data.redis.enabled", "false", "lind.data.mongo.enabled", "false")));

		new LindDataMiddlewareAutoConfigurationExcludeEnvironmentPostProcessor().postProcessEnvironment(environment,
				new SpringApplication());

		assertThat(environment.getProperty(EXCLUDE_KEY, String[].class)).contains(
				"org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration",
				"org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration");
	}

	@Test
	void mergesWithExistingSpringAutoConfigureExclude() {
		StandardEnvironment environment = new StandardEnvironment();
		environment.getPropertySources()
				.addLast(new MapPropertySource("app",
						java.util.Map.of("spring.autoconfigure.exclude",
								new String[] { "com.example.LegacyConfiguration" }, "lind.data.elasticsearch.enabled",
								"false")));

		new LindDataMiddlewareAutoConfigurationExcludeEnvironmentPostProcessor().postProcessEnvironment(environment,
				new SpringApplication());

		assertThat(environment.getProperty(EXCLUDE_KEY, String[].class)).contains("com.example.LegacyConfiguration",
				"org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchClientAutoConfiguration");
	}

}