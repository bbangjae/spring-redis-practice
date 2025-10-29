package com.example.redis.item;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
//Entity 대신 RedisHash
@RedisHash("item")
public class Item implements Serializable {


    // String 타입 -> UUID 생성
    @Id
    private String id;

    private String name;
    private String description;
    private Integer price;
}
