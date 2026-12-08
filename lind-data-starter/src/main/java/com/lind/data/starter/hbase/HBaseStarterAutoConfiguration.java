package com.lind.data.starter.hbase;

import com.lind.data.starter.LindDataProperties;
import java.io.IOException;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.client.Connection;
import org.apache.hadoop.hbase.client.ConnectionFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ConditionalOnClass(name = "org.apache.hadoop.hbase.client.Connection")
@ConditionalOnProperty(prefix = "lind.data.hbase", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(LindDataProperties.class)
@Import(HBaseStarterAutoConfiguration.HBaseBeans.class)
public class HBaseStarterAutoConfiguration {

	@org.springframework.context.annotation.Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(name = "org.apache.hadoop.hbase.client.Connection")
	static class HBaseBeans {

		@Bean(destroyMethod = "close")
		@ConditionalOnMissingBean
		Connection hbaseConnection(LindDataProperties properties) throws IOException {
			LindDataProperties.Hbase hbase = properties.getHbase();
			org.apache.hadoop.conf.Configuration conf = HBaseConfiguration.create();
			conf.set("hbase.zookeeper.quorum", hbase.getZookeeperQuorum());
			conf.set("hbase.zookeeper.property.clientPort", hbase.getZookeeperClientPort());
			conf.set("zookeeper.znode.parent", hbase.getZookeeperZnodeParent());
			return ConnectionFactory.createConnection(conf);
		}

		@Bean
		@ConditionalOnMissingBean
		LindHBaseTemplate lindHBaseTemplate(Connection hbaseConnection) {
			return new LindHBaseTemplate(hbaseConnection);
		}

	}

}