package com.example.redis.cache.repository;

import com.example.redis.cache.domain.CacheItemOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CacheOrderRepository
    extends JpaRepository<CacheItemOrder, Long> { }