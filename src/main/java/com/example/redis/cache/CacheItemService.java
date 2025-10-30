package com.example.redis.cache;

import com.example.redis.cache.domain.CacheItem;
import com.example.redis.cache.domain.CacheItemDto;
import com.example.redis.cache.repository.CacheItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheItemService {
    private final CacheItemRepository itemRepository;

    // 메서드의 결과는 캐싱 처리
    // cacheNames: 메서드로 인해서 만들어질 캐시를 지칭하는 이름
    // key: 캐시 데이터를 구분하기 위해 활용하는 값
    @Cacheable(cacheNames = "itemCache", key = "args[0]")
    public CacheItemDto getItemById(Long id) {
        return itemRepository.findById(id)
                .map(CacheItemDto::fromEntity)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Cacheable(cacheNames = "itemAllCache", key = "methodName")
    public List<CacheItemDto> getAllItems() {
        return itemRepository.findAll()
            .stream()
            .map(CacheItemDto::fromEntity)
            .toList();
    }

    @CachePut(cacheNames = "itemCache", key = "#result.id")
    // 동시에 전체 목록 캐시("itemAllCache")는 더 이상 유효하지 않으므로 전부 삭제
    @CacheEvict(cacheNames = "itemAllCache", allEntries = true)
    public CacheItemDto createItem(CacheItemDto dto) {
        return CacheItemDto.fromEntity(itemRepository.save(CacheItem.builder()
            .name(dto.getName())
            .description(dto.getDescription())
            .price(dto.getPrice())
            .build()));
    }

    @CachePut(cacheNames = "itemCache", key = "args[0]")
    // 키 지정도 가능
    @CacheEvict(cacheNames = "itemAllCache", key = "'getAllItems'")
    public CacheItemDto updateItem(Long id, CacheItemDto dto) {
        CacheItem item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        item.setName(dto.getName());
        item.setDescription(dto.getDescription());
        item.setPrice(dto.getPrice());
        return CacheItemDto.fromEntity(itemRepository.save(item));
    }

    public void deleteItem(Long id) {
        itemRepository.deleteById(id);
    }

    @Cacheable(
        cacheNames = "itemSearchCache",
        key = "{ args[0], args[1].pageNumber, args[1].pageSize }"
    )
    public Page<CacheItemDto> searchByName(String query, Pageable pageable) {
        return itemRepository.findAllByNameContains(query, pageable)
            .map(CacheItemDto::fromEntity);
    }

}
