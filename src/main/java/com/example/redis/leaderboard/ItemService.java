package com.example.redis.leaderboard;

import com.example.redis.leaderboard.domain.Item;
import com.example.redis.leaderboard.domain.ItemDto;
import com.example.redis.leaderboard.domain.ItemOrder;
import com.example.redis.leaderboard.repository.ItemJpaRepository;
import com.example.redis.leaderboard.repository.OrderJpaRepository;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
public class ItemService {
    private final ItemJpaRepository itemRepository;
    private final OrderJpaRepository orderRepository;
    private final ZSetOperations<String, ItemDto> rankOps;

    public ItemService(
        ItemJpaRepository itemRepository,
        OrderJpaRepository orderRepository,
        RedisTemplate<String, ItemDto> rankTemplate
    ) {
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.rankOps = rankTemplate.opsForZSet();
    }

    public void purchase(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        orderRepository.save(ItemOrder.builder()
                .item(item)
                .count(1)
                .build());
        rankOps.incrementScore("soldRanks", ItemDto.fromEntity(item), 1);
    }

    public List<ItemDto> getMostSold() {
        // LinkedHashSet로 반환 -> 순서 보장
        Set<ItemDto> ranks = rankOps.reverseRange("soldRanks", 0, 9);

        if (ranks == null) {
            return Collections.emptyList();
        }

        return ranks.stream().toList();
    }
}
