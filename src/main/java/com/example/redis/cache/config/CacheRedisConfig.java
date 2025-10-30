package com.example.redis.cache.config;

import com.example.redis.cache.domain.CacheItemDto;
import com.example.redis.cache.domain.CacheItemOrderDto;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;

/**
 * Cache 패키지의 RedisTemplate 설정
 *
 * Spring Cache Manager와는 별개로, Redis 자료구조를 직접 사용하기 위한 RedisTemplate 설정
 * - Sorted Set을 활용한 상품 판매 순위 관리
 * - List를 활용한 주문 대기열 관리
 */
@Configuration
public class CacheRedisConfig {

    /**
     * 상품 판매 순위 관리용 RedisTemplate
     *
     * 용도: Sorted Set(ZSet)을 활용한 실시간 판매 순위 집계
     * - Key: String (예: "soldRanks")
     * - Value: CacheItemDto (판매된 상품 정보)
     * - Score: 판매 횟수 (자동 정렬)
     *
     * 직렬화:
     * - Key: String 직렬화 (UTF-8)
     * - Value: JSON 직렬화 (가독성 및 타입 안정성)
     *
     * @param redisConnectionFactory Redis 연결 팩토리
     * @return CacheItemDto 타입의 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, CacheItemDto> cacheRankTemplate(
        RedisConnectionFactory redisConnectionFactory
    ) {
        RedisTemplate<String, CacheItemDto> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(RedisSerializer.string()); // 🔑 Key: UTF-8 문자열
        template.setValueSerializer(RedisSerializer.json()); // 📦 Value: JSON 형태
        return template;
    }

    /**
     * 주문 대기열 관리용 RedisTemplate
     *
     * 용도: List를 활용한 비동기 주문 처리 큐
     * - Key: String (예: "orderCache::behind", "orderCache::now")
     * - Value: CacheItemOrderDto (주문 정보)
     *
     * 직렬화:
     * - Key: String 직렬화 (UTF-8)
     * - Value: Java 직렬화 (Serializable 객체 저장)
     *
     * 동작 방식:
     * 1. 주문 요청 시 orderCache::behind 리스트에 추가 (RPUSH)
     * 2. 스케줄러가 주기적으로 orderCache::behind → orderCache::now로 이름 변경
     * 3. orderCache::now의 모든 주문을 DB에 일괄 저장
     * 4. orderCache::now 삭제
     *
     * @param redisConnectionFactory Redis 연결 팩토리
     * @return CacheItemOrderDto 타입의 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, CacheItemOrderDto> cacheOrderTemplate(
        RedisConnectionFactory redisConnectionFactory
    ) {
        RedisTemplate<String, CacheItemOrderDto> template =
            new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);
        template.setKeySerializer(RedisSerializer.string()); // 🔑 Key: UTF-8 문자열
        template.setValueSerializer(RedisSerializer.java()); // 📦 Value: Java 직렬화
        return template;
    }
}
