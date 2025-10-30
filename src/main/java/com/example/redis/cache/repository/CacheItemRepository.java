package com.example.redis.cache.repository;

import com.example.redis.cache.domain.CacheItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CacheItemRepository extends JpaRepository<CacheItem, Long> {
    Page<CacheItem> findAllByNameContains(String name, Pageable pageable);
}
