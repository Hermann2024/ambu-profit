package com.profitambu.cpam.security;

import com.profitambu.cpam.application.PlanFeatureService;
import com.profitambu.cpam.application.BillingOptionService;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;

@Component
public class PlanAuthorizationInterceptor implements HandlerInterceptor {

    private final PlanFeatureService planFeatureService;
    private final BillingOptionService billingOptionService;

    public PlanAuthorizationInterceptor(PlanFeatureService planFeatureService, BillingOptionService billingOptionService) {
        this.planFeatureService = planFeatureService;
        this.billingOptionService = billingOptionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RequiredPlan requiredPlan = handlerMethod.getMethodAnnotation(RequiredPlan.class);

        if (requiredPlan == null) {
            return true; // No plan requirement
        }

        String tenantId = (String) request.getAttribute("tenantId");
        if (tenantId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"error\": \"No tenant ID in request\"}");
            return false;
        }

        var billingOption = billingOptionService.getBillingOptionByTenantId(tenantId);
        if (billingOption.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"No billing plan found\"}");
            return false;
        }

        String planCode = billingOption.get().getBillingMode();
        String[] allowedPlans = requiredPlan.plans();

        if (!Arrays.asList(allowedPlans).contains(planCode)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.getWriter().write("{\"error\": \"Feature not available in your plan (" + planCode + ")\", \"feature\": \"" + requiredPlan.feature() + "\", \"requiredPlans\": " + Arrays.toString(allowedPlans) + "}");
            return false;
        }

        return true;
    }
}
