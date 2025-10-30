# Spring Boot + Redis Practice

Spring Boot와 Redis를 활용한 학습 프로젝트입니다.  
캐시, 세션 관리, 장바구니, 리더보드 등 실무에서 자주 사용되는 Redis 활용 패턴을 구현했습니다.

## 프로젝트 개요

Redis의 다양한 활용 사례를 Spring Boot 환경에서 학습하고 구현하는 것을 목표로 합니다.

## 🛠️ 기술 스택

- **Java 17**
- **Spring Boot 3.5.6**
- **Spring Data Redis**
- **Spring Session Data Redis**
- **Spring Data JPA**
- **H2 Database** (데이터 저장용)

## 주요 기능

### 1. 캐싱 (Caching)
- Spring Cache 추상화를 활용한 데이터 캐싱
- `@Cacheable`, `@CacheEvict`, `@CachePut` 어노테이션 활용
- 상품 및 주문 데이터 캐싱 예제

**패키지**: `com.example.redis.cache`

### 2. 세션 관리 (Session Management)
- Spring Session을 활용한 분산 세션 관리
- Redis 기반 세션 저장소 구현
- 세션 데이터 저장 및 조회

**패키지**: `com.example.redis.session`

### 3. 장바구니 (Shopping Cart)
- Redis Hash 자료구조를 활용한 장바구니 구현
- 상품 추가, 수량 변경, 삭제 기능
- 사용자별 장바구니 관리

**패키지**: `com.example.redis.cart`

### 4. 리더보드 (Leaderboard)
- Redis Sorted Set을 활용한 랭킹 시스템
- 상품 판매량 기반 실시간 순위 관리
- Top N 조회 기능

**패키지**: `com.example.redis.leaderboard`

### 5. 상점 관리 (Store)
- 상점 정보 캐싱 및 관리
- 페이지네이션 지원

**패키지**: `com.example.redis.store`

## API 엔드포인트

### 캐싱 예제
- `POST /cache/items` - 상품 생성 (캐시 저장)
- `GET /cache/items/{id}` - 상품 조회 (캐시 활용)
- `PUT /cache/items/{id}` - 상품 수정 (캐시 갱신)
- `DELETE /cache/items/{id}` - 상품 삭제 (캐시 삭제)

### 세션 관리
- `POST /session/login` - 세션 생성
- `GET /session/info` - 세션 정보 조회

### 장바구니
- `POST /cart/items` - 장바구니에 상품 추가
- `GET /cart` - 장바구니 조회
- `PUT /cart/items/{itemId}` - 상품 수량 변경
- `DELETE /cart/items/{itemId}` - 장바구니에서 상품 제거

### 리더보드
- `POST /leaderboard/items` - 상품 생성
- `POST /leaderboard/orders` - 주문 생성 (판매량 증가)
- `GET /leaderboard/rank` - 판매량 기준 상위 상품 조회

### 상점 관리
- `POST /stores` - 상점 생성
- `GET /stores` - 상점 목록 조회 (캐싱)
- `GET /stores/{id}` - 상점 상세 조회

## 프로젝트 구조

```
src/main/java/com/example/redis/
├── cache/                    # 캐싱 예제
│   ├── config/              # Redis 및 Cache 설정
│   ├── domain/              # 엔티티 및 DTO
│   ├── repository/          # JPA Repository
│   ├── CacheItemController.java
│   └── CacheItemService.java
├── session/                 # 세션 관리
│   └── SessionController.java
├── cart/                    # 장바구니
│   ├── config/
│   ├── domain/
│   ├── CartController.java
│   └── CartService.java
├── leaderboard/            # 리더보드
│   ├── domain/
│   ├── repository/
│   ├── ItemController.java
│   ├── ItemService.java
│   └── RankRedisConfig.java
├── store/                  # 상점 관리
│   ├── config/
│   ├── domain/
│   ├── repository/
│   ├── StoreController.java
│   └── StoreService.java
└── RedisApplication.java
```

## 학습 포인트

### 1. Redis 자료구조 활용
- **String**: 간단한 키-값 저장, 캐싱
- **Hash**: 장바구니 같은 객체 저장
- **Sorted Set**: 리더보드, 랭킹 시스템

### 2. Spring Cache 추상화
- 선언적 캐싱 (@Cacheable, @CacheEvict 등)
- 다양한 캐시 전략 (TTL, Eviction Policy)

### 3. 분산 세션 관리
- Spring Session을 활용한 세션 클러스터링
- 무상태(Stateless) 애플리케이션 구현

### 4. RedisTemplate 활용
- 직접적인 Redis 명령 실행
- 커스텀 시리얼라이저 설정

## 주요 설정 클래스

- `RedisConfig`: 기본 Redis 설정
- `CacheConfig`: Spring Cache 설정
- `CacheRedisConfig`: 캐싱용 RedisTemplate 설정
- `CartRedisConfig`: 장바구니용 RedisTemplate 설정
- `RankRedisConfig`: 리더보드용 RedisTemplate 설정


## 참고 자료

- [Spring Data Redis 공식 문서](https://spring.io/projects/spring-data-redis)
- [Redis 공식 문서](https://redis.io/documentation)
- [Spring Session 공식 문서](https://spring.io/projects/spring-session)


---

**학습 중 발견한 내용이나 개선사항을 정리하며 꾸준히 업데이트합니다.** 