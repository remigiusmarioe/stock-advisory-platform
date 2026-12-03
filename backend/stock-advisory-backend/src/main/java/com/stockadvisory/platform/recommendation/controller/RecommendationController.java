package com.stockadvisory.platform.recommendation.controller;



import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.recommendation.dto.RecommendationRequest;
import com.stockadvisory.platform.recommendation.dto.RecommendationResponse;
import com.stockadvisory.platform.recommendation.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping
    public ResponseEntity<RecommendationResponse> createRecommendation(
            @RequestBody RecommendationRequest request) {
        log.info("Creating recommendation for symbol={}", request.getStockSymbol());

        return ResponseEntity.ok(
                recommendationService.createRecommendation(request)
        );
    }


    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> getAllRecommendations() {
        log.info("Fetching all recommendations");
        return ResponseEntity.ok(recommendationService.getAllRecommendations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecommendationResponse> getRecommendationById(@PathVariable Long id) {
        log.info("Fetching recommendation id={}", id);
        return ResponseEntity.ok(recommendationService.getRecommendationById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecommendationResponse> updateRecommendation(
            @PathVariable Long id,
            @RequestBody RecommendationRequest request) {
        log.info("Updating recommendation id={} symbol={}", id, request.getStockSymbol());
        return ResponseEntity.ok(recommendationService.updateRecommendation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecommendation(@PathVariable Long id) {
        log.info("Deleting recommendation id={}", id);
        recommendationService.deleteRecommendation(id);
        return ResponseEntity.ok("Recommendation deleted successfully");
    }
}