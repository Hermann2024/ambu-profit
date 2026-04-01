package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.MarginPrediction;
import com.profitambu.cpam.persistence.MarginPredictionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MarginPredictionService {

    private final MarginPredictionRepository marginPredictionRepository;

    public MarginPredictionService(MarginPredictionRepository marginPredictionRepository) {
        this.marginPredictionRepository = marginPredictionRepository;
    }

    public MarginPrediction predictMargin(String tenantId, LocalDateTime predictedDate) {
        MarginPrediction prediction = new MarginPrediction(tenantId, predictedDate);
        // Simulate AI prediction (replace with real ML model)
        prediction.setPredictedMargin(BigDecimal.valueOf(Math.random() * 5000 + 2000));
        prediction.setPredictedRevenue(BigDecimal.valueOf(Math.random() * 10000 + 5000));
        prediction.setConfidenceScore(Math.random() * 30 + 70); // 70-100%
        prediction.setTrend(Math.random() > 0.5 ? "UP" : Math.random() > 0.5 ? "DOWN" : "STABLE");
        prediction.setRiskLevel(Math.random() > 0.6 ? "LOW" : Math.random() > 0.3 ? "MEDIUM" : "HIGH");
        setRecommendation(prediction);
        return marginPredictionRepository.save(prediction);
    }

    private void setRecommendation(MarginPrediction prediction) {
        if (prediction.getRiskLevel().equals("HIGH")) {
            prediction.setRecommendation("Alerte: risque de baisse de marge. Revoir les tarifs ou reduire les couts.");
        } else if (prediction.getTrend().equals("UP")) {
            prediction.setRecommendation("Positif: tendance haussiere. Maintenir la strategie actuelle.");
        } else {
            prediction.setRecommendation("Stable: marge stable. Surveiller les variations.");
        }
    }

    public List<MarginPrediction> getPredictionsByTenant(String tenantId) {
        return marginPredictionRepository.findByTenantId(tenantId);
    }

    public MarginPrediction getLatestPrediction(String tenantId) {
        List<MarginPrediction> predictions = marginPredictionRepository.findByTenantId(tenantId);
        return predictions.isEmpty() ? null : predictions.get(predictions.size() - 1);
    }
}
