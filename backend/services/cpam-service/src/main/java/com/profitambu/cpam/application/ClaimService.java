package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.Claim;
import com.profitambu.cpam.persistence.ClaimRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final WebClient webClient;

    public ClaimService(ClaimRepository claimRepository, WebClient.Builder webClientBuilder) {
        this.claimRepository = claimRepository;
        this.webClient = webClientBuilder.baseUrl("https://api.cpam.fr").build();
    }

    public Claim submitClaim(String tripId, String patientId, BigDecimal amount) {
        Claim claim = new Claim(tripId, patientId, amount);
        claim.setSubmittedAt(LocalDateTime.now());
        return claimRepository.save(claim);
    }

    public Optional<Claim> getClaim(Long id) {
        return claimRepository.findById(id);
    }

    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }

    public Claim updateClaimStatus(Long id, String status) {
        Optional<Claim> optionalClaim = claimRepository.findById(id);
        if (optionalClaim.isPresent()) {
            Claim claim = optionalClaim.get();
            claim.setStatus(status);
            claim.setProcessedAt(LocalDateTime.now());
            return claimRepository.save(claim);
        }
        throw new RuntimeException("Claim not found");
    }

    public String sendToCpam(Long claimId) {
        Optional<Claim> optionalClaim = claimRepository.findById(claimId);
        if (optionalClaim.isPresent()) {
            Claim claim = optionalClaim.get();
            // Send claim data to CPAM API
            try {
                String response = webClient.post()
                        .uri("/submit-claim")
                        .bodyValue(claim)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block(); // For simplicity, blocking call
                claim.setStatus("SUBMITTED");
                claimRepository.save(claim);
                return "Claim " + claimId + " sent to CPAM: " + response;
            } catch (Exception e) {
                return "Failed to send claim " + claimId + " to CPAM: " + e.getMessage();
            }
        }
        return "Claim not found";
    }
}