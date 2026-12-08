package com.lind.data.starter.redis.redisson;

import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Redisson 场景自动配置：存在 {@link RedissonClient} 时装配 {@link LindRedisson}。
 */
@AutoConfiguration
@ConditionalOnClass(name = "org.redisson.api.RedissonClient")
@ConditionalOnProperty(prefix = "lind.data.redisson", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import(RedissonStarterAutoConfiguration.RedissonBeans.class)
public class RedissonStarterAutoConfiguration {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.redisson.api.RedissonClient")
	@ConditionalOnBean(RedissonClient.class)
	static class RedissonBeans {

		@Bean
		@ConditionalOnMissingBean
		LindRedisson lindRedisson(RedissonClient redissonClient) {
			return new LindRedisson(redissonClient);
		}

	}

}