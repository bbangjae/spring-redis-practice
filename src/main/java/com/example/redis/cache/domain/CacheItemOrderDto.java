package com.example.redis.cache.domain;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CacheItemOrderDto implements Serializable {

    private Long id;
    private Long itemId;
    private Integer count;

    public static CacheItemOrderDto fromEntity(CacheItemOrder entity) {
        return CacheItemOrderDto.builder()
            .id(entity.getId())
            .itemId(entity.getItemId())
            .count(entity.getCount())
            .build();
    }
}