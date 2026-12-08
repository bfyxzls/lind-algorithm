package com.lind.data.starter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * 启动最早阶段：按 {@code lind.data.*.enabled} 排除中间件 AutoConfiguration。
 */
public class LindDataMiddlewareAutoConfigurationExcludeEnvironmentPostProcessor
		implements EnvironmentPostProcessor, Ordered {

	@Override
	public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
		LindDataMiddlewareAutoConfigurationExcludes.apply(environment);
	}

	@Override
	public int getOrder() {
		return Ordered.LOWEST_PRECEDENCE;
	}

}