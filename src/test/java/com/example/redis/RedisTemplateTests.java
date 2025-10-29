package com.example.redis;


import com.example.redis.item.ItemDto;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@SpringBootTest
public class RedisTemplateTests {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    public void stringOpsTest() {

        //문자열 조작을 위한 클래스
        ValueOperations<String, String> ops
            // 지금 RedisTemplate에 설정된 타입을 바탕으로
            //redis 문자열을 조각할거다
            = stringRedisTemplate.opsForValue();

        ops.set("simplekey", "simplevalue");
        System.out.println(ops.get("simplekey"));

        // 집합을 다루기 위한 클래스
        SetOperations<String, String> setOps
            = stringRedisTemplate.opsForSet();

        setOps.add("hobbies", "games");
        setOps.add("hobbies", "coding", "alcohol");

        System.out.println(setOps.size("hobbies"));

        stringRedisTemplate.expire("hobbies", 10, TimeUnit.SECONDS);
        stringRedisTemplate.delete("simplekey");
    }


    @Autowired
    private RedisTemplate<String, ItemDto> itemRedisTemplate;

    @Test
    public void itemRedisTemplateTest() {
        ValueOperations<String, ItemDto> ops
            = itemRedisTemplate.opsForValue();
        ops.set("my:Keyboard", ItemDto.builder()
            .name("키보등")
            .price(200000)
            .description("GOD")
            .build());

        System.out.println(ops.get("my:Keyboard"));

        ops.set("my:mouse", ItemDto.builder()
            .name("마우스")
            .price(1000)
            .description("GOOD")
            .build());
    }
}
