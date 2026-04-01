package com.profitambu.payment.domain;

import java.util.List;
import java.util.Map;

public final class PlanCatalog {

    private static final Map<String, PlanDefinition> PLANS = Map.of(
            "BASIC", new PlanDefinition("BASIC", "ProfitAmbu Basic", 9900L, 14, false),
            "STANDARD", new PlanDefinition("STANDARD", "ProfitAmbu Standard", 19900L, 14, true),
            "PREMIUM", new PlanDefinition("PREMIUM", "ProfitAmbu Premium", 30000L, 14, false)
    );

    private PlanCatalog() {
    }

    public static List<PlanDefinition> all() {
        return List.of(
                PLANS.get("BASIC"),
                PLANS.get("STANDARD"),
                PLANS.get("PREMIUM")
        );
    }

    public static PlanDefinition byCode(String code) {
        if (code == null) {
            return null;
        }
        return PLANS.get(code.toUpperCase());
    }

    public record PlanDefinition(
            String code,
            String displayName,
            long unitAmountCents,
            int trialDays,
            boolean recommended
    ) {
    }
}
