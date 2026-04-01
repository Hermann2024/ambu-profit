package com.profitambu.cpam.application;

import com.profitambu.cpam.domain.PlanFeature;
import com.profitambu.cpam.persistence.PlanFeatureRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlanFeatureService {

    private final PlanFeatureRepository planFeatureRepository;

    public PlanFeatureService(PlanFeatureRepository planFeatureRepository) {
        this.planFeatureRepository = planFeatureRepository;
    }

    public void initializePlanFeatures() {
        // BASIC Plan
        if (planFeatureRepository.findByPlanCode("BASIC").isEmpty()) {
            PlanFeature basicPlan = new PlanFeature("BASIC");
            basicPlan.setInvoiceTracking(false);
            basicPlan.setAutoReminders(false);
            basicPlan.setCreditNotes(false);
            basicPlan.setEmailReminders(true);
            basicPlan.setSmsReminders(false);
            basicPlan.setWebhooks(false);
            basicPlan.setCustomInvoicing(false);
            basicPlan.setBulkOperations(false);
            basicPlan.setMaxDocuments(3);
            basicPlan.setMaxRemindersPerInvoice(0);
            planFeatureRepository.save(basicPlan);
        }

        // STANDARD Plan
        if (planFeatureRepository.findByPlanCode("STANDARD").isEmpty()) {
            PlanFeature standardPlan = new PlanFeature("STANDARD");
            standardPlan.setInvoiceTracking(true);
            standardPlan.setAutoReminders(true);
            standardPlan.setReminderAt30Days(true);
            standardPlan.setReminderAt45Days(true);
            standardPlan.setCreditNotes(true);
            standardPlan.setEmailReminders(true);
            standardPlan.setSmsReminders(false);
            standardPlan.setWebhooks(false);
            standardPlan.setCustomInvoicing(true);
            standardPlan.setBulkOperations(false);
            standardPlan.setMaxDocuments(10);
            standardPlan.setMaxRemindersPerInvoice(2);
            planFeatureRepository.save(standardPlan);
        }

        // PREMIUM Plan
        if (planFeatureRepository.findByPlanCode("PREMIUM").isEmpty()) {
            PlanFeature premiumPlan = new PlanFeature("PREMIUM");
            premiumPlan.setInvoiceTracking(true);
            premiumPlan.setAutoReminders(true);
            premiumPlan.setReminderAt14Days(true);
            premiumPlan.setReminderAt30Days(true);
            premiumPlan.setReminderAt45Days(true);
            premiumPlan.setCreditNotes(true);
            premiumPlan.setMultilingualReminders(true);
            premiumPlan.setEmailReminders(true);
            premiumPlan.setSmsReminders(true);
            premiumPlan.setWebhooks(true);
            premiumPlan.setCustomInvoicing(true);
            premiumPlan.setBulkOperations(true);
            premiumPlan.setMaxDocuments(50);
            premiumPlan.setMaxRemindersPerInvoice(5);
            planFeatureRepository.save(premiumPlan);
        }
    }

    public Optional<PlanFeature> getPlanFeatures(String planCode) {
        return planFeatureRepository.findByPlanCode(planCode);
    }

    public boolean hasFeature(String planCode, String featureName) {
        Optional<PlanFeature> planFeature = planFeatureRepository.findByPlanCode(planCode);
        if (planFeature.isEmpty()) {
            return false;
        }

        PlanFeature pf = planFeature.get();
        return switch (featureName) {
            case "invoiceTracking" -> pf.getInvoiceTracking();
            case "autoReminders" -> pf.getAutoReminders();
            case "reminderAt14Days" -> pf.getReminderAt14Days();
            case "reminderAt30Days" -> pf.getReminderAt30Days();
            case "reminderAt45Days" -> pf.getReminderAt45Days();
            case "creditNotes" -> pf.getCreditNotes();
            case "smsReminders" -> pf.getSmsReminders();
            case "webhooks" -> pf.getWebhooks();
            case "customInvoicing" -> pf.getCustomInvoicing();
            case "bulkOperations" -> pf.getBulkOperations();
            default -> false;
        };
    }
}