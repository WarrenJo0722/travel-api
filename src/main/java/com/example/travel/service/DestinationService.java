package com.example.travel.service;

import com.example.travel.entity.Destination;
import com.example.travel.repository.DestinationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationRepository destinationRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY_PREFIX = "destination:";
    private static final long CACHE_TTL = 10; // 10분

    // 전체 조회 (캐싱 없음 - 비교용)
    public List<Destination> getAllDestinations() {
        log.info("[PostgreSQL] 전체 조회 (캐싱 없음)");
        return destinationRepository.findAll();
    }


    // 단건 조회
//    @Cacheable(value = "destination", key = "#id")
//    public Destination getDestination(Long id) {
//        return destinationRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("여행지를 찾을 수 없습니다."));
//    }

    // 단건 조회 (캐싱 적용)
    public Destination getDestination(Long id) {
        String cacheKey = CACHE_KEY_PREFIX + id;

        // 1. Redis에서 먼저 확인
        Destination cached = (Destination) redisTemplate.opsForValue().get(cacheKey);

        if (cached != null) {
            log.info("[Redis] 캐시 HIT - ID: {}", id);
            return cached;
        }

        log.info("[Redis] 캐시 MISS - ID: {}", id);
        log.info("[PostgreSQL] DB 조회 시작 - ID: {}", id);

        // 2. DB 조회 (일부러 느리게)
        try {
            Thread.sleep(2000); // 2초 지연
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("여행지를 찾을 수 없습니다."));

        log.info("[PostgreSQL] DB 조회 완료 - ID: {}", id);

        // 3. Redis에 저장 (10분 TTL)
        redisTemplate.opsForValue().set(cacheKey, destination, CACHE_TTL, TimeUnit.MINUTES);
        log.info("[Redis] 캐시 저장 완료 - ID: {}", id);

        return destination;
    }

    // 생성
    @Transactional
    public Destination createDestination(Destination destination) {
        log.info("[PostgreSQL] 여행지 생성 - {}", destination.getName());
        return destinationRepository.save(destination);
    }


    // 수정 (캐시 무효화)
    @Transactional
    public Destination updateDestination(Long id, Destination updateData) {
        log.info("[PostgreSQL] 여행지 수정 - ID: {}", id);

        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("여행지를 찾을 수 없습니다."));

        destination.setName(updateData.getName());
        destination.setCountry(updateData.getCountry());
        destination.setDescription(updateData.getDescription());
        destination.setRating(updateData.getRating());

        Destination saved = destinationRepository.save(destination);

        // 캐시 삭제
        String cacheKey = CACHE_KEY_PREFIX + id;
        redisTemplate.delete(cacheKey);
        log.info("[Redis] 캐시 삭제 - ID: {}", id);

        return saved;
    }

    // 삭제 (캐시 무효화)
    @Transactional
    public void deleteDestination(Long id) {
        log.info("[PostgreSQL] 여행지 삭제 - ID: {}", id);
        destinationRepository.deleteById(id);

        // 캐시 삭제
        String cacheKey = CACHE_KEY_PREFIX + id;
        redisTemplate.delete(cacheKey);
        log.info("[Redis] 캐시 삭제 - ID: {}", id);
    }

    // 국가로 검색
    public List<Destination> getDestinationsByCountry(String country) {
        log.info("국가별 여행지 조회 - {}", country);
        return destinationRepository.findByCountry(country);
    }

    // 키워드 검색
    public List<Destination> searchDestinations(String keyword) {
        log.info("여행지 검색 - 키워드: {}", keyword);
        return destinationRepository.findByNameContaining(keyword);
    }

    // 평점 높은 순
    public List<Destination> getTopRatedDestinations() {
        log.info("평점 높은 여행지 조회");
        return destinationRepository.findAllOrderByRatingDesc();
    }
}