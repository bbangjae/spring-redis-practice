package com.example.redis.store;

import com.example.redis.store.domain.StoreDto;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("stores")
public class StoreController {
    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    @PostMapping
    public StoreDto store(
            @RequestBody StoreDto dto
    ) {
        return service.create(dto);
    }

    @GetMapping
    public List<StoreDto> readAll() {
        return service.getStores();
    }

    @GetMapping("{id}")
    public StoreDto read(
            @PathVariable("id")
            Long id
    ) {
        return service.getStore(id);
    }

    @PutMapping("{id}")
    public StoreDto update(
            @PathVariable("id")
            Long id,
            @RequestBody
            StoreDto dto
    ) {
        return service.updateStore(id, dto);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable("id")
            Long id
    ) {
        service.deleteStore(id);
    }
}
