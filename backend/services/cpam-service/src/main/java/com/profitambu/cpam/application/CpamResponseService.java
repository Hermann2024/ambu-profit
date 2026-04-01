package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.CpamResponse;
import com.profitambu.cpam.persistence.CpamResponseRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CpamResponseService {

    private final CpamResponseRepository cpamResponseRepository;

    public CpamResponseService(CpamResponseRepository cpamResponseRepository) {
        this.cpamResponseRepository = cpamResponseRepository;
    }

    public CpamResponse recordCpamResponse(Long claimId, String responseType, String reason, String cpamRefNumber) {
        CpamResponse response = new CpamResponse(claimId, responseType, reason);
        response.setCpamRefNumber(cpamRefNumber);
        return cpamResponseRepository.save(response);
    }

    public Optional<CpamResponse> getResponseByClaimId(Long claimId) {
        return cpamResponseRepository.findByClaimId(claimId);
    }

    public CpamResponse recordFullResponse(Long claimId, String responseType, String reason, 
                                          String cpamRefNumber, String details) {
        CpamResponse response = recordCpamResponse(claimId, responseType, reason, cpamRefNumber);
        response.setDetails(details);
        return cpamResponseRepository.save(response);
    }
}