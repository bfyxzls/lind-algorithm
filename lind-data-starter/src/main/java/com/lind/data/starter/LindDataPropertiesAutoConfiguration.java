package com.lind.data.starter;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 仅注册 {@link LindDataProperties}，与各中间件 AutoConfiguration 解耦。
 */
@AutoConfiguration
@EnableConfigurationProperties(LindDataProperties.class)
public class LindDataPropertiesAutoConfiguration {

}