package com.lind.data.starter.redis;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.StringRedisTemplate;

@AutoConfiguration
@ConditionalOnClass(name = "org.springframework.data.redis.core.StringRedisTemplate")
@ConditionalOnProperty(prefix = "lind.data.redis", name = "enabled", havingValue = "true", matchIfMissing = true)
@Import(RedisStarterAutoConfiguration.RedisBeans.class)
public class RedisStarterAutoConfiguration {

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.springframework.data.redis.core.StringRedisTemplate")
	@ConditionalOnBean(StringRedisTemplate.class)
	static class RedisBeans {

		@Bean
		@ConditionalOnMissingBean
		LindSpringRedis lindSpringRedis(StringRedisTemplate stringRedisTemplate) {
			return new LindSpringRedis(stringRedisTemplate);
		}

	}

}