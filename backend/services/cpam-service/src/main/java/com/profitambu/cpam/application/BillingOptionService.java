package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.BillingOption;
import com.profitambu.cpam.persistence.BillingOptionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BillingOptionService {

    private final BillingOptionRepository billingOptionRepository;

    public BillingOptionService(BillingOptionRepository billingOptionRepository) {
        this.billingOptionRepository = billingOptionRepository;
    }

    public BillingOption createOrUpdateBillingOption(String tenantId, String billingMode, Integer paymentDays, 
                                                     String paymentMethod, Boolean includeVAT, Double vatRate, 
                                                     Boolean autoSendToLCpam) {
        Optional<BillingOption> existingOption = billingOptionRepository.findByTenantId(tenantId);
        
        BillingOption option;
        if (existingOption.isPresent()) {
            option = existingOption.get();
            option.setBillingMode(billingMode);
            option.setPaymentDays(paymentDays);
            option.setPaymentMethod(paymentMethod);
            option.setIncludeVAT(includeVAT);
            option.setVatRate(vatRate);
            option.setAutoSendToLCpam(autoSendToLCpam);
            option.setUpdatedAt(LocalDateTime.now());
        } else {
            option = new BillingOption(tenantId, billingMode, paymentDays, paymentMethod);
            option.setIncludeVAT(includeVAT);
            option.setVatRate(vatRate);
            option.setAutoSendToLCpam(autoSendToLCpam);
        }
        return billingOptionRepository.save(option);
    }

    public Optional<BillingOption> getBillingOptionByTenantId(String tenantId) {
        return billingOptionRepository.findByTenantId(tenantId);
    }

    public Optional<BillingOption> getBillingOptionById(Long id) {
        return billingOptionRepository.findById(id);
    }

    public List<BillingOption> getAllBillingOptions() {
        return billingOptionRepository.findAll();
    }

    public void deleteBillingOption(Long id) {
        billingOptionRepository.deleteById(id);
    }
}