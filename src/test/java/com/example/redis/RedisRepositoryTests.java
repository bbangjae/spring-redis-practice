package com.example.redis;


import com.example.redis.item.Item;
import com.example.redis.item.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class RedisRepositoryTests {

    @Autowired
    private ItemRepository itemRepository;

    @Test
    public void createTest() {
        Item item = Item.builder()
            .name("keyboard")
            .description("키보드2")
            .price(10000)
            .build();

        itemRepository.save(item);
    }

    @Test
    public void readOneTest() {
        Item item = itemRepository.findById(1L)
            .orElseThrow();
        System.out.println(item);
    }

    @Test
    public void updateTest() {
        Item item = itemRepository.findById(1L)
            .orElseThrow();

        item.setDescription("<On sale>");
        item = itemRepository.save(item);
        System.out.println(item.getDescription());
    }

    @Test
    public void deleteTest() {
        itemRepository.deleteById(1L);
    }
}
