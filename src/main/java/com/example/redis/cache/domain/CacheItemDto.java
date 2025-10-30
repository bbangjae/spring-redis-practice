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
public class CacheItemDto implements Serializable {
    private Long id;
    private String name;
    private String description;
    private Integer price;

    public static CacheItemDto fromEntity(CacheItem item) {
        return CacheItemDto.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .build();
    }
}
