package com.profitambu.trip.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripRepository extends JpaRepository<TripEntity, String> {
    List<TripEntity> findTop20ByTenantIdOrderByCreatedAtDesc(String tenantId);
}
