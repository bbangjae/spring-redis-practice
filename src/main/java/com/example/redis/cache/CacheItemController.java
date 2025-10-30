package com.example.redis.cache;

import com.example.redis.cache.domain.CacheItemDto;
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
    public CacheItemDto create(
            @RequestBody
            CacheItemDto itemDto
    ) {
        return itemService.createItem(itemDto);
    }

    @GetMapping
    public List<CacheItemDto> readAll() {
        return itemService.getAllItems();
    }

    @GetMapping("{id}")
    public CacheItemDto readOne(
            @PathVariable("id")
            Long id
    ) {
        return itemService.getItemById(id);
    }

    @PutMapping("{id}")
    public CacheItemDto update(
            @PathVariable("id")
            Long id,
            @RequestBody
            CacheItemDto dto
    ) {
        return itemService.updateItem(id, dto);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable
            Long id
    ) {
        itemService.deleteItem(id);
    }

    @GetMapping("search")
    public Page<CacheItemDto> search(
        @RequestParam(name = "q") String query,
        Pageable pageable
    ) {
        return itemService.searchByName(query, pageable);
    }
}
