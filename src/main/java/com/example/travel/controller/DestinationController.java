package com.example.travel.controller;

import com.example.travel.entity.Destination;
import com.example.travel.service.DestinationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
@RequiredArgsConstructor
public class DestinationController {

    private final DestinationService destinationService;

    // 전체 조회
    @GetMapping
    public List<Destination> getAllDestinations() {
        return destinationService.getAllDestinations();
    }

    // 단건 조회
    @GetMapping("/{id}")
    public Destination getDestination(@PathVariable Long id) {
        return destinationService.getDestination(id);
    }

    // 생성
    @PostMapping
    public Destination createDestination(@RequestBody Destination destination) {
        return destinationService.createDestination(destination);
    }

    // 수정
    @PutMapping("/{id}")
    public Destination updateDestination(
            @PathVariable Long id,
            @RequestBody Destination destination) {
        return destinationService.updateDestination(id, destination);
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDestination(@PathVariable Long id) {
        destinationService.deleteDestination(id);
        return ResponseEntity.ok().build();
    }
}