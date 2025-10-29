package com.example.redis.leaderboard.repository;

import com.example.redis.leaderboard.domain.ItemOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderJpaRepository extends JpaRepository<ItemOrder, Long> {

}