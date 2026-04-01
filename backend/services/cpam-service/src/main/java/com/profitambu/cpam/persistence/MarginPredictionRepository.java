package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.MarginPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarginPredictionRepository extends JpaRepository<MarginPrediction, Long> {
    List<MarginPrediction> findByTenantId(String tenantId);
}
