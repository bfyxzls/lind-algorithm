package com.lind.data.starter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

/**
 * 根据 {@code lind.data.*.enabled} 写入 {@code spring.autoconfigure.exclude}。
 */
final class LindDataMiddlewareAutoConfigurationExcludes {

	static final String EXCLUDE_KEY = "spring.autoconfigure.exclude";

	private static final String PROPERTY_SOURCE = "lindDataMiddlewareAutoConfigurationExcludes";

	private LindDataMiddlewareAutoConfigurationExcludes() {
	}

	static void apply(ConfigurableEnvironment environment) {
		Set<String> additions = new LinkedHashSet<>();
		if (!isEnabled(environment, "lind.data.redis.enabled", true)) {
			additions.add("org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration");
			additions.add("org.springframework.boot.autoconfigure.data.redis.RedisRepositoriesAutoConfiguration");
			additions.add(
					"org.springframework.boot.actuate.autoconfigure.data.redis.RedisHealthContributorAutoConfiguration");
			additions.add(
					"org.springframework.boot.actuate.autoconfigure.data.redis.RedisReactiveHealthContributorAutoConfiguration");
		}
		if (!isEnabled(environment, "lind.data.redisson.enabled", true)) {
			additions.add("org.redisson.spring.starter.RedissonAutoConfigurationV2");
		}
		if (!isEnabled(environment, "lind.data.mongo.enabled", true)) {
			additions.add("org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration");
			additions.add("org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration");
			additions.add("org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration");
			additions.add("org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration");
			additions.add("org.springframework.boot.autoconfigure.data.mongo.MongoReactiveDataAutoConfiguration");
			additions.add(
					"org.springframework.boot.actuate.autoconfigure.data.mongo.MongoHealthContributorAutoConfiguration");
			additions.add(
					"org.springframework.boot.actuate.autoconfigure.data.mongo.MongoReactiveHealthContributorAutoConfiguration");
		}
		if (!isEnabled(environment, "lind.data.doris.enabled", false)) {
			appendJdbcExcludesWhenNoBusinessDataSource(environment, additions);
		}
		if (!isEnabled(environment, "lind.data.elasticsearch.enabled", true)) {
			additions.add("org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchClientAutoConfiguration");
			additions.add(
					"org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration");
			additions.add(
					"org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchRepositoriesAutoConfiguration");
			additions.add(
					"org.springframework.boot.actuate.autoconfigure.elasticsearch.ElasticsearchRestHealthContributorAutoConfiguration");
		}
		if (additions.isEmpty()) {
			return;
		}
		Set<String> merged = new LinkedHashSet<>();
		String[] existing = Binder.get(environment).bind(EXCLUDE_KEY, String[].class).orElse(new String[0]);
		for (String item : existing) {
			if (item != null && !item.isBlank()) {
				merged.add(item.trim());
			}
		}
		merged.addAll(additions);
		environment.getPropertySources().remove(PROPERTY_SOURCE);
		environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE,
				java.util.Map.of(EXCLUDE_KEY, new ArrayList<>(merged).toArray(new String[0]))));
	}

	private static void appendJdbcExcludesWhenNoBusinessDataSource(ConfigurableEnvironment environment,
			Set<String> additions) {
		if (environment.containsProperty("spring.datasource.url")) {
			return;
		}
		additions.add("org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration");
		additions.add("org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration");
		additions.add("org.springframework.boot.autoconfigure.jdbc.JdbcTemplateAutoConfiguration");
		additions.add(
				"org.springframework.boot.actuate.autoconfigure.jdbc.DataSourceHealthContributorAutoConfiguration");
	}

	private static boolean isEnabled(ConfigurableEnvironment environment, String key, boolean defaultValue) {
		return Binder.get(environment).bind(key, Boolean.class).orElse(defaultValue);
	}

}