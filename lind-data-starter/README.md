# lind-data-starter

Spring Boot 3 Starter：在官方 Spring Data Redis / MongoDB / Elasticsearch、Apache HBase Client 与 Apache Doris 之上提供场景封装与自动配置。

与 [`lind-data-frameless`](../lind-data-frameless/README.md)（无 Spring、直连客户端）互补：Boot 应用优先本模块。

## 包文档

| 包 | 说明文档 |
|---|---|
| Redis / Redisson | [redis/readme.md](src/main/java/com/lind/data/starter/redis/readme.md)（含 Redisson 锁与延迟队列） |
| MongoDB | [mongodb/readme.md](src/main/java/com/lind/data/starter/mongodb/readme.md) |
| Elasticsearch | [elasticsearch/readme.md](src/main/java/com/lind/data/starter/elasticsearch/readme.md) |
| HBase | [hbase/readme.md](src/main/java/com/lind/data/starter/hbase/readme.md) |
| Doris | [doris/readme.md](src/main/java/com/lind/data/starter/doris/readme.md) |

## 依赖

```xml
<dependency>
  <groupId>com.lind</groupId>
  <artifactId>lind-data-starter</artifactId>
  <version>${project.version}</version>
</dependency>

<!-- 引用本 starter 时会传递以下依赖；若仅用配置开关、暂不接中间件，请配 lind.data.*.enabled=false（见下文） -->
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<!-- Redisson 分布式锁 / 延迟队列（延时任务） -->
<dependency>
  <groupId>org.redisson</groupId>
  <artifactId>redisson-spring-boot-starter</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
<!-- HBase 无官方 Boot Starter，需显式引入 -->
<dependency>
  <groupId>org.apache.hbase</groupId>
  <artifactId>hbase-client</artifactId>
</dependency>
<!-- Doris：MySQL 协议 JDBC + Stream Load -->
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
</dependency>
```

## 自动配置

| 开关 | 默认 | Bean |
|------|------|------|
| `lind.data.redis.enabled` | `true` | `LindSpringRedis`（需已有 `StringRedisTemplate`） |
| `lind.data.redisson.enabled` | `true` | `LindRedisson`（需已有 `RedissonClient`） |
| `lind.data.mongo.enabled` | `true` | `LindSpringMongo`（需已有 `MongoTemplate`） |
| `lind.data.elasticsearch.enabled` | `true` | `LindSpringElasticsearch`（需已有 `ElasticsearchOperations`） |
| `lind.data.hbase.enabled` | `false` | `Connection` + `LindHBaseTemplate` |
| `lind.data.doris.enabled` | `false` | `DataSource`（可选）+ `JdbcTemplate` + `DorisStreamLoad` + `LindSpringDoris` |

连接信息使用 Spring Boot 官方属性；HBase / Doris 使用 `lind.data.hbase.*` / `lind.data.doris.*`，详见对应包文档。

### `enabled=false` 时会发生什么？

`LindDataProperties`（`lind.data.*`）的 `enabled` 同时管两件事：

1. **Lind 场景 Bean**：各 `*StarterAutoConfiguration` 上的 `@ConditionalOnProperty` 为 `false` 时不注册 `LindSpringRedis` 等。
2. **生态 AutoConfiguration**：`LindDataMiddlewareAutoConfigurationExcludeEnvironmentPostProcessor` 会把 Spring Boot（及 Redisson）对应自动配置写入 `spring.autoconfigure.exclude`，避免未装中间件或不想连库时仍初始化 `RedisConnectionFactory` 等。

仅引用 `lind-data-starter`、且各项 `enabled=false` 时，**不必**在业务 `pom` 里引入 Redis/Mongo/ES 等 starter。要用某中间件时：显式加依赖 + 将该中间件的 `lind.data.*.enabled=true` + 配置官方连接属性。

## 快速用法

```java
@Autowired LindSpringRedis redis;
redis.cache().set("k", "v", Duration.ofMinutes(5));
redis.tryRun("order:1", () -> { /* 自动 unlock */ });
redis.lock("order:2", Duration.ofSeconds(30)).tryRun(() -> { /* 固定租约 */ });
redis.rateLimiter("api:ip", 100, Duration.ofSeconds(1)).tryAcquire();
redis.delayQueue("jobs").scheduleAfterMillis("payload", 5_000);
redis.idGenerator("order:seq").nextId();

@Autowired LindRedisson redisson; // redisson-spring-boot-starter
redisson.tryRun("order:3", () -> { /* Redisson 看门狗锁 */ });
redisson.delayQueue("delay:tasks").scheduleAfter("close-1", Duration.ofSeconds(30));
redisson.delayQueue("delay:tasks").startConsumer(msg -> { /* 延时任务 */ });

@Autowired LindSpringMongo mongo;
mongo.documents().insert(entity);
mongo.documents().nextSequence("order");
mongo.query().findAnd(Order.class, 1, 20,
    Criteria.where("status").is("PAID"), Criteria.where("amount").gte(100));
mongo.aggregation().groupCount("orders", "status");

@Autowired LindSpringElasticsearch es;
es.documents().save(doc);
es.search().multiMatch("耳机", List.of("title", "desc"), 1, 20, Product.class);
es.aggregation().terms("brand.keyword", 10, Product.class);

@Autowired LindHBaseTemplate hbase;
hbase.putString("t", "rk", "cf", "q", "v");

@Autowired LindSpringDoris doris; // lind.data.doris.enabled=true
doris.jdbc().queryForList("select 1");
doris.streamLoad().loadJson("ods_event", "[{\"id\":1}]");
```

## 规范说明

- 使用 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册自动配置（Boot 3）。
- `@ConditionalOnClass` / `@ConditionalOnBean` / `@ConditionalOnProperty` 保证按需装配。
- 场景类可被用户自定义 Bean 覆盖（`@ConditionalOnMissingBean`）。
- 场景单测 mock 底层 Template / Connection，不强制本机中间件。
