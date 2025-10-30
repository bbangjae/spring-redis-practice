package com.example.redis.cache;

import com.example.redis.cache.domain.CacheItemDto;
import com.example.redis.cache.domain.CacheItemOrderDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("cached-items")
@RequiredArgsConstructor
public class CacheItemController {

    private final CacheItemService itemService;

    @PostMapping
    public CacheItemDto create(@RequestBody CacheItemDto dto) {
        return itemService.createItem(dto);
    }

    @GetMapping
    public List<CacheItemDto> readAll() {
        return itemService.getAllItems();
    }

    @GetMapping("{id}")
    public CacheItemDto readOne(@PathVariable("id") Long id) {
        return itemService.getItemById(id);
    }

    @PutMapping("{id}")
    public CacheItemDto update(
        @PathVariable("id") Long id,
        @RequestBody CacheItemDto dto
    ) {
        return itemService.updateItem(id, dto);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        itemService.deleteItem(id);
    }

    @GetMapping("search")
    public Page<CacheItemDto> search(
        @RequestParam("q") String query,
        Pageable pageable
    ) {
        return itemService.searchByName(query, pageable);
    }

    /**
     * 상품 구매 (비동기 주문 처리)
     *
     * 동작:
     * 1. 주문 정보를 Redis List에 추가 (즉시 응답)
     * 2. 판매 순위 Sorted Set 갱신
     * 3. 스케줄러가 주기적으로 DB에 일괄 저장
     *
     */
    @PostMapping("/purchase")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void purchase(@RequestBody CacheItemOrderDto dto) {
        itemService.purchase(dto);
    }

    /**
     * 판매량 Top 10 상품 조회
     *
     * Redis Sorted Set("soldRanks")을 활용한 실시간 순위 집계
     *
     * @return 판매량 상위 10개 상품 목록 (내림차순)
     */
    @GetMapping("/ranks")
    public List<CacheItemDto> getRanks() {
        return itemService.getMostSold();
    }
}
