package com.lind.data.starter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(classes = LindDataExcludeAutoConfigurationIntegrationTest.TestApplication.class,
		properties = { "lind.data.redis.enabled=false", "lind.data.mongo.enabled=false",
				"lind.data.elasticsearch.enabled=false", "lind.data.redisson.enabled=false" })
class LindDataExcludeAutoConfigurationIntegrationTest {

	@Autowired
	private Environment environment;

	@Test
	void environmentListsMiddlewareAutoConfigurationExcludes() {
		assertThat(environment.getProperty(LindDataMiddlewareAutoConfigurationExcludes.EXCLUDE_KEY, String[].class))
				.contains("org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration",
						"org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration");
	}

	@SpringBootApplication
	static class TestApplication {

	}

}