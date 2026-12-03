package com.stockadvisory.platform.recommendation.service;



import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.recommendation.dto.RecommendationRequest;
import com.stockadvisory.platform.recommendation.dto.RecommendationResponse;
import com.stockadvisory.platform.recommendation.entity.Recommendation;
import com.stockadvisory.platform.recommendation.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;

    // CREATE
    public RecommendationResponse createRecommendation(RecommendationRequest request) {
        log.info("Creating recommendation for symbol={}", request.getStockSymbol());

        Optional<Recommendation> existing =
                recommendationRepository.findTopByStockSymbolOrderByCreatedAtDesc(
                        request.getStockSymbol());

        if (existing.isPresent()) {
            log.info("Recommendation already exists for symbol={}", request.getStockSymbol());
            throw new RuntimeException("Recommendation already exists for this stock.");
        }

        Recommendation recommendation = new Recommendation();

        recommendation.setStockSymbol(request.getStockSymbol());
        recommendation.setRecommendation(request.getRecommendation());
        recommendation.setTargetPrice(request.getTargetPrice());
        recommendation.setStopLoss(request.getStopLoss());
        recommendation.setReason(request.getReason());
        recommendation.setCreatedAt(LocalDateTime.now());

        Recommendation saved = recommendationRepository.save(recommendation);
        log.info("Recommendation created with id={} symbol={}", saved.getId(), saved.getStockSymbol());

        return mapToResponse(saved);
    }

    // GET ALL
    public List<RecommendationResponse> getAllRecommendations() {
        log.info("Fetching all recommendations");
        return recommendationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET BY ID
    public RecommendationResponse getRecommendationById(Long id) {
        log.info("Fetching recommendation id={}", id);
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        return mapToResponse(recommendation);
    }

    // UPDATE
    public RecommendationResponse updateRecommendation(Long id, RecommendationRequest request) {
        log.info("Updating recommendation id={} symbol={}", id, request.getStockSymbol());
        Recommendation recommendation = recommendationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        recommendation.setStockSymbol(request.getStockSymbol());
        recommendation.setRecommendation(request.getRecommendation());
        recommendation.setTargetPrice(request.getTargetPrice());
        recommendation.setStopLoss(request.getStopLoss());
        recommendation.setReason(request.getReason());

        Recommendation updated = recommendationRepository.save(recommendation);
        log.info("Recommendation updated with id={} symbol={}", updated.getId(), updated.getStockSymbol());

        return mapToResponse(updated);
    }

    // DELETE
    public void deleteRecommendation(Long id) {
        log.info("Deleting recommendation id={}", id);
        recommendationRepository.deleteById(id);
        log.info("Recommendation deleted id={}", id);
    }

    // Mapper
    private RecommendationResponse mapToResponse(Recommendation recommendation) {
        RecommendationResponse response = new RecommendationResponse();

        response.setId(recommendation.getId());
        response.setStockSymbol(recommendation.getStockSymbol());
        response.setRecommendation(recommendation.getRecommendation());
        response.setTargetPrice(recommendation.getTargetPrice());
        response.setStopLoss(recommendation.getStopLoss());
        response.setReason(recommendation.getReason());
        response.setCreatedAt(recommendation.getCreatedAt());

        return response;
    }
}