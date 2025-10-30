package com.example.redis.cache;

import com.example.redis.cache.domain.CacheItem;
import com.example.redis.cache.domain.CacheItemDto;
import com.example.redis.cache.domain.CacheItemOrder;
import com.example.redis.cache.domain.CacheItemOrderDto;
import com.example.redis.cache.repository.CacheItemRepository;
import com.example.redis.cache.repository.CacheOrderRepository;
import jakarta.transaction.Transactional;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Cache 패키지의 상품(Item) 관련 비즈니스 로직 처리 서비스
 *
 * 주요 기능:
 * 1. Spring Cache를 활용한 상품 조회/생성/수정 (CacheManager 사용)
 * 2. Redis Sorted Set을 활용한 실시간 판매 순위 관리
 * 3. Redis List를 활용한 비동기 주문 처리 큐
 *
 * 캐시 전략:
 * - itemCache: 개별 상품 캐시 (TTL: 10초)
 * - itemAllCache: 전체 상품 목록 캐시 (TTL: 10초)
 * - itemSearchCache: 검색 결과 캐시 (TTL: 10초)
 */
@Slf4j
@Service
public class CacheItemService {

    private final CacheItemRepository itemRepository;
    private final CacheOrderRepository orderRepository;

    // Redis Sorted Set 연산 객체 (판매 순위 관리용)
    private final ZSetOperations<String, CacheItemDto> rankOps;

    // Redis 주문 템플릿 및 List 연산 객체 (주문 대기열 관리용)
    private final RedisTemplate<String, CacheItemOrderDto> orderTemplate;
    private final ListOperations<String, CacheItemOrderDto> orderOps;

    /**
     * 생성자를 통한 의존성 주입
     *
     * @param itemRepository 상품 JPA 레포지토리
     * @param orderRepository 주문 JPA 레포지토리
     * @param cacheRankTemplate 판매 순위용 RedisTemplate (Sorted Set 사용)
     * @param cacheOrderTemplate 주문 대기열용 RedisTemplate (List 사용)
     */
    public CacheItemService(
        CacheItemRepository itemRepository,
        CacheOrderRepository orderRepository,
        RedisTemplate<String, CacheItemDto> cacheRankTemplate,
        RedisTemplate<String, CacheItemOrderDto> cacheOrderTemplate
    ) {
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.rankOps = cacheRankTemplate.opsForZSet();
        this.orderTemplate = cacheOrderTemplate;
        this.orderOps = this.orderTemplate.opsForList();
    }

    /**
     * ID로 상품 단건 조회
     *
     * 캐시 전략:
     * - Cache Name: itemCache
     * - Cache Key: 상품 ID (args[0])
     * - 캐시 히트 시: DB 조회 없이 Redis에서 반환
     * - 캐시 미스 시: DB 조회 후 결과를 캐시에 저장
     *
     * @param id 조회할 상품 ID
     * @return 상품 정보 DTO
     * @throws ResponseStatusException 상품을 찾을 수 없는 경우 404 에러
     */
    @Cacheable(cacheNames = "itemCache", key = "args[0]")
    public CacheItemDto getItemById(Long id) {
        return itemRepository
            .findById(id)
            .map(CacheItemDto::fromEntity)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND)
            );
    }

    /**
     * 전체 상품 목록 조회
     *
     * 캐시 전략:
     * - Cache Name: itemAllCache
     * - Cache Key: 메서드 이름 ("getAllItems")
     * - 전체 목록은 자주 조회되므로 캐싱으로 DB 부하 감소
     *
     * @return 전체 상품 목록
     */
    @Cacheable(cacheNames = "itemAllCache", key = "methodName")
    public List<CacheItemDto> getAllItems() {
        return itemRepository
            .findAll()
            .stream()
            .map(CacheItemDto::fromEntity)
            .toList();
    }

    /**
     * 새로운 상품 생성
     *
     * 캐시 전략:
     * - @CachePut: 생성된 상품을 즉시 itemCache에 저장 (key: 생성된 ID)
     * - @CacheEvict: 전체 목록 캐시(itemAllCache) 무효화
     *   → 새 상품이 추가되었으므로 기존 전체 목록 캐시는 더 이상 유효하지 않음
     *
     * @param dto 생성할 상품 정보
     * @return 생성된 상품 정보 (ID 포함)
     */
    @CachePut(cacheNames = "itemCache", key = "#result.id")
    @CacheEvict(cacheNames = "itemAllCache", allEntries = true)
    public CacheItemDto createItem(CacheItemDto dto) {
        return CacheItemDto.fromEntity(
            itemRepository.save(
                CacheItem.builder()
                    .name(dto.getName())
                    .description(dto.getDescription())
                    .price(dto.getPrice())
                    .build()
            )
        );
    }

    /**
     * 상품 정보 수정
     *
     * 캐시 전략:
     * - @CachePut: 수정된 상품 정보를 itemCache에 갱신 (key: 상품 ID)
     * - @CacheEvict: 전체 목록 캐시(itemAllCache) 중 특정 키만 삭제
     *   → key = "'getAllItems'" 형태로 구체적인 키 지정 가능
     *
     * @param id 수정할 상품 ID
     * @param dto 수정할 상품 정보
     * @return 수정된 상품 정보
     * @throws ResponseStatusException 상품을 찾을 수 없는 경우 404 에러
     */
    @CachePut(cacheNames = "itemCache", key = "args[0]")
    @CacheEvict(cacheNames = "itemAllCache", key = "'getAllItems'")
    public CacheItemDto updateItem(Long id, CacheItemDto dto) {
        CacheItem item = itemRepository
            .findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND)
            );
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        return CacheItemDto.fromEntity(itemRepository.save(item));
    }

    /**
     * 상품 삭제
     *
     * 주의: 캐시 무효화 로직이 없으므로, 필요시 @CacheEvict 추가 권장
     *
     * @param id 삭제할 상품 ID
     */
    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }

    /**
     * 상품명으로 검색 (페이징 지원)
     *
     * 캐시 전략:
     * - Cache Name: itemSearchCache
     * - Cache Key: { 검색어, 페이지 번호, 페이지 크기 } 조합
     *   → 동일한 검색 조건에 대해서만 캐시 히트
     *
     * @param query 검색할 상품명
     * @param pageable 페이징 정보
     * @return 검색 결과 페이지
     */
    @Cacheable(
        cacheNames = "itemSearchCache",
        key = "{ args[0], args[1].pageNumber, args[1].pageSize }"
    )
    public Page<CacheItemDto> searchByName(String query, Pageable pageable) {
        return itemRepository
            .findAllByNameContains(query, pageable)
            .map(CacheItemDto::fromEntity);
    }

    /**
     * 상품 구매 처리 (비동기 주문 + 실시간 순위 갱신)
     *
     * 동작 흐름:
     * 1. 상품 존재 여부 확인 (DB 조회)
     * 2. 주문 정보를 Redis List에 추가 (orderCache::behind)
     *    → 즉시 DB에 저장하지 않고 대기열에 적재
     * 3. Sorted Set의 상품 점수를 1 증가 (soldRanks)
     *    → 실시간 판매 순위에 반영
     *
     * 장점:
     * - DB 부하 감소 (배치 처리로 일괄 저장)
     * - 실시간 순위 집계 가능
     *
     * @param dto 주문 정보 (상품 ID, 수량 등)
     * @throws ResponseStatusException 상품을 찾을 수 없는 경우 404 에러
     */
    public void purchase(CacheItemOrderDto dto) {
        // 1. 상품 존재 여부 검증
        CacheItem item = itemRepository
            .findById(dto.getItemId())
            .orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND)
            );

        // 2. 주문 대기열에 추가 (Redis List - RPUSH)
        orderOps.rightPush("orderCache::behind", dto);

        // 3. 판매 순위 갱신 (Redis Sorted Set - ZINCRBY)
        rankOps.incrementScore(
            "soldRanks", // Key: 판매 순위 Sorted Set
            CacheItemDto.fromEntity(item), // Member: 상품 정보
            1 // Score 증가량: 1
        );
    }

    /**
     * 주문 대기열을 DB에 일괄 저장하는 스케줄러
     *
     * 실행 주기: 20초마다 자동 실행
     *
     * 동작 흐름:
     * 1. orderCache::behind 키 존재 여부 확인
     *    → 대기 중인 주문이 없으면 종료
     * 2. orderCache::behind → orderCache::now로 이름 변경 (RENAME)
     *    → 새로운 주문은 계속 behind에 쌓이고, now는 처리 대상으로 고정
     * 3. orderCache::now의 모든 주문을 List로 가져오기 (LRANGE 0 -1)
     * 4. Entity로 변환 후 DB에 일괄 저장 (saveAll)
     * 5. orderCache::now 삭제 (DEL)
     *
     * 장점:
     * - 주문 요청과 DB 저장을 분리하여 응답 속도 향상
     * - 배치 처리로 DB INSERT 부하 감소
     * - RENAME 방식으로 처리 중에도 새 주문 접수 가능
     */
    @Transactional
    @Scheduled(fixedRate = 20, timeUnit = TimeUnit.SECONDS)
    public void insertOrders() {
        // 1. 대기 중인 주문 확인
        boolean exists = Optional.ofNullable(
            orderTemplate.hasKey("orderCache::behind")
        ).orElse(false);

        if (!exists) {
            log.info("no orders in cache");
            return;
        }

        // 2. 처리 대상 큐로 이름 변경 (새 주문은 계속 behind에 적재됨)
        orderTemplate.rename("orderCache::behind", "orderCache::now");

        // 3. 처리 대상 큐의 모든 주문 가져오기 및 DB 저장
        Long orderCount = orderOps.size("orderCache::now");
        log.info("saving {} orders to db", orderCount);

        orderRepository.saveAll(
            orderOps
                .range("orderCache::now", 0, -1)
                .stream()
                .map(dto ->
                    CacheItemOrder.builder()
                        .itemId(dto.getItemId())
                        .count(dto.getCount())
                        .build()
                )
                .toList()
        );

        // 4. 처리 완료된 큐 삭제
        orderTemplate.delete("orderCache::now");
    }

    /**
     * 판매량 Top 10 상품 조회
     *
     * Redis Sorted Set 활용:
     * - Key: "soldRanks"
     * - Member: CacheItemDto (상품 정보)
     * - Score: 판매 횟수
     * - reverseRange: Score 내림차순으로 0~9 범위 조회 (상위 10개)
     *
     * @return 판매량 상위 10개 상품 목록 (내림차순)
     */
    public List<CacheItemDto> getMostSold() {
        // Sorted Set에서 상위 10개 조회 (Score 높은 순)
        Set<CacheItemDto> ranks = rankOps.reverseRange("soldRanks", 0, 9);

        if (ranks == null) {
            return Collections.emptyList();
        }

        return ranks.stream().toList();
    }
}
