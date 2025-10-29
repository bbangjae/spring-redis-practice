package com.example.redis.item;

import com.example.redis.item.repository.ItemOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("item-orders")
@RequiredArgsConstructor
public class ItemOrderController {

    private final ItemOrderRepository itemOrderRepository;

    @PostMapping
    public ItemOrder create(
        @RequestBody
        ItemOrder itemOrder
    ) {
        return itemOrderRepository.save(itemOrder);
    }
}
