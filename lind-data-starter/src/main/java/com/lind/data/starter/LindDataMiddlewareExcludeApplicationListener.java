package com.lind.data.starter;

import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * 在 ConfigData（application.yml）全部就绪后再应用一次排除，避免仅依赖 {@link EnvironmentPostProcessor}
 * 时个别运行方式（IDE 直接 main）读不到配置。
 */
public class LindDataMiddlewareExcludeApplicationListener
		implements ApplicationListener<ApplicationEnvironmentPreparedEvent>, Ordered {

	@Override
	public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
		ConfigurableEnvironment environment = event.getEnvironment();
		LindDataMiddlewareAutoConfigurationExcludes.apply(environment);
	}

	@Override
	public int getOrder() {
		return Ordered.LOWEST_PRECEDENCE;
	}

}