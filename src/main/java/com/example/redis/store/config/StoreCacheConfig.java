package com.example.redis.store.config;

import java.sql.Time;
import java.time.Duration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.CacheKeyPrefix;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
@EnableCaching
public class StoreCacheConfig {

    @Bean(name = "storeCacheManager")
    public RedisCacheManager cacheManager(
        RedisConnectionFactory redisConnectionFactory
    ) {
        // 1️⃣ 기본 캐시 설정 (Global Default Configuration)
        // 모든 캐시에 공통으로 적용되는 기본 정책을 정의함.
        //
        // - null 값 캐싱 비활성화
        // - TTL(Time To Live): 120초 유지 후 자동 만료
        // - 캐시 키 접두사(prefix) 방식: simple() → cacheName::key 형태로 구성
        // - 값(Value) 직렬화 방식: RedisSerializer.java() → Java 직렬화 기반 저장
        RedisCacheConfiguration configuration =
            RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()                   // ❌ null 값은 캐시하지 않음
                .entryTtl(Duration.ofSeconds(120))            // ⏱ 기본 TTL: 120초
                .computePrefixWith(CacheKeyPrefix.simple())   // 🔑 키 네임스페이스: cacheName::key
                .serializeValuesWith(                         // 🧩 캐시 Value 직렬화 방식 지정
                    SerializationPair.fromSerializer(
                        RedisSerializer.java()                // Java 직렬화 (ObjectStream 방식)
                    )
                );


        // 2️⃣ 개별 캐시 설정 (Per-Cache Configuration)
        // 특정 캐시 이름("storeCache")에만 별도의 정책을 적용할 수 있음.
        // - TTL: 20초
        // - Time To Idle 활성화: 접근할 때마다 TTL 리셋
        // - Value 직렬화 방식: JSON 기반 직렬화

        RedisCacheConfiguration individual =
            RedisCacheConfiguration.defaultCacheConfig()
                .disableCachingNullValues()                 // null 캐싱 비활성화
                .entryTtl(Duration.ofSeconds(20))           // ⏱ storeCache만 TTL 20초
                .enableTimeToIdle()                         // 💡 TTL이 idle 기준으로 갱신 (최근 접근 시간 기준)
                .computePrefixWith(CacheKeyPrefix.simple()) // 동일하게 cacheName::key 형태
                .serializeValuesWith(
                    SerializationPair.fromSerializer(
                        RedisSerializer.json() // JSON 직렬화 (가독성 ↑, 이식성 ↑)
                    )
                );

        return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(configuration)
            .withCacheConfiguration("storeCache", individual)
            .build();
    }
}
