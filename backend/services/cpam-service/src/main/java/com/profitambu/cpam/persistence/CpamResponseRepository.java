package com.profitambu.cpam.persistence;

import com.profitambu.cpam.domain.CpamResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CpamResponseRepository extends JpaRepository<CpamResponse, Long> {
    Optional<CpamResponse> findByClaimId(Long claimId);
}
