package com.example.travel.service;

import com.example.travel.entity.Destination;
import com.example.travel.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
}