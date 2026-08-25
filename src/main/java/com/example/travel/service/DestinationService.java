package com.example.travel.service;

import com.example.travel.entity.Destination;
import com.example.travel.repository.DestinationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationRepository destinationRepository;

    // 전체 조회
    public List<Destination> getAllDestinations() {
        return destinationRepository.findAll();
    }

    // 단건 조회
    public Destination getDestination(Long id) {
        return destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("여행지를 찾을 수 없습니다."));
    }

    // 생성
    @Transactional
    public Destination createDestination(Destination destination) {
        return destinationRepository.save(destination);
    }

    // 수정
    @Transactional
    public Destination updateDestination(Long id, Destination updateData) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("여행지를 찾을 수 없습니다."));

        destination.setName(updateData.getName());
        destination.setCountry(updateData.getCountry());
        destination.setDescription(updateData.getDescription());
        destination.setRating(updateData.getRating());

        return destinationRepository.save(destination);
    }

    // 삭제
    @Transactional
    public void deleteDestination(Long id) {
        destinationRepository.deleteById(id);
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