package com.example.redis.leaderboard.repository;

import com.example.redis.leaderboard.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemJpaRepository extends JpaRepository<Item, Long> {
}
