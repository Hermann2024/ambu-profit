## Plan-Based Feature Access Control ✅

### Système de Blocage Implémenté

**Annotation `@RequiredPlan`** sur chaque endpoint pour contrôler l'accès selon le plan.

### Matrice d'Accès par Plan

| Feature | BASIC | STANDARD | PREMIUM |
|---------|:-----:|:--------:|:-------:|
| **Invoices** | ✅ | ✅ | ✅ |
| **Claims** | ✅ | ✅ | ✅ |
| **Documents Upload** | ✅ (max 3) | ✅ (max 10) | ✅ (max 50) |
| **Invoice Tracking** | ❌ | ✅ | ✅ |
| **Email Reminders** | ✅ | ✅ | ✅ |
| **SMS Reminders** | ❌ | ❌ | ✅ |
| **Credit Notes** | ❌ | ✅ | ✅ |
| **Margin Predictions** | ❌ | ✅ | ✅ |
| **AI Recommendations** | ❌ | ✅ | ✅ |
| **Webhooks** | ❌ | ❌ | ✅ |
| **Accounting Exports** | ❌ | ✅ | ✅ |
| **Benchmarking** | ❌ | ✅ | ✅ |

### Endpoints Bloqués par Plan

#### **PREDICTIONS (STANDARD/PREMIUM only)**
```
❌ BASIC: POST /api/cpam/advanced/predictions/{tenantId}
         → 403 Forbidden: "Feature not available in your plan (BASIC). Required plans: STANDARD, PREMIUM"

✅ STANDARD/PREMIUM: POST /api/cpam/advanced/predictions/{tenantId}
                   → 200 OK: Predictions generated
```

#### **WEBHOOKS (PREMIUM only)**
```
❌ BASIC/STANDARD: POST /api/cpam/webhooks/register
                  → 403 Forbidden: "Feature not available in your plan. Required plans: PREMIUM"
                  
✅ PREMIUM: POST /api/cpam/webhooks/register
           → 200 OK: Webhook registered
```

#### **SMS REMINDERS (PREMIUM only)**
```
❌ BASIC/STANDARD: POST /api/cpam/advanced/notifications?type=SMS
                  → 403 Forbidden: "SMS not available in your plan"
                  
✅ PREMIUM: POST /api/cpam/advanced/notifications?type=SMS
           → 200 OK: SMS queued
```

### Fonctionnement Technique

**Flow:**
1. Client envoie request avec Bearer token JWT
2. `JwtAuthenticationFilter` extrait `tenantId` du token
3. `PlanAuthorizationInterceptor` intercepte la request
4. Vérifie si endpoint a annotation `@RequiredPlan`
5. Récupère le `billingOption` du tenant
6. Vérifie si plan dans liste allowed
7. Si NON → 403 Forbidden + détails manquants
8. Si OUI → request continue

### Test Conformité

```bash
# 1. Login avec BASIC plan (tenantId=basic-demo)
curl -X POST http://localhost:8089/api/cpam/auth/login \
  -d "userId=admin&tenantId=basic-demo"
# Response: { "token": "eyJ...", "userId": "admin", "tenantId": "basic-demo" }

# 2. Essayer accéder predictions
curl -H "Authorization: Bearer eyJ..." \
  http://localhost:8089/api/cpam/advanced/predictions/basic-demo
# Response 403: { "error": "Feature not available in your plan (BASIC)" }

# 3. Login avec PREMIUM plan
curl -X POST http://localhost:8089/api/cpam/auth/login \
  -d "userId=admin&tenantId=premium-demo"

# 4. Essayer predictions
curl -H "Authorization: Bearer eyJ..." \
  http://localhost:8089/api/cpam/advanced/predictions/premium-demo
# Response 200: { "predictedMargin": 2500, "trend": "UP", ... }

# 5. Essayer webhooks avec STANDARD plan
curl -H "Authorization: Bearer eyJ..." \
  -X POST http://localhost:8089/api/cpam/webhooks/register \
  -d "tenantId=standard-demo&url=https://...&event=invoice.created"
# Response 403: { "error": "Feature not available in your plan (STANDARD)" }
```

### Configuration Plans

Chaque plan nécessite une entrée `BillingOption` en BDD :

```sql
INSERT INTO billing_options (tenant_id, billing_mode, payment_days, payment_method, include_vat, vat_rate, auto_send_to_cpam, created_at, updated_at)
VALUES 
('basic-demo', 'SINGLE_INVOICE', 30, 'BANK_TRANSFER', false, 20.0, false, NOW(), NOW()),
('standard-demo', 'MONTHLY', 30, 'BANK_TRANSFER', true, 20.0, true, NOW(), NOW()),
('premium-demo', 'MONTHLY', 30, 'DIRECT_DEBIT', true, 20.0, true, NOW(), NOW());
```

### Status: ✅ PLAN GATING ACTIVE