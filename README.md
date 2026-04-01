# ProfitAmbu

Plateforme SaaS B2B pour entreprises d'ambulance, inspiree d'Uber, orientee profit temps reel, dispatch intelligent et pilotage multi-agences.

## Monorepo

- `backend/`: microservices Spring Boot, Spring Cloud, Kafka, PostgreSQL, Redis
- `frontend/`: application Next.js pour le dashboard patron et le portail commercial
- `mobile/`: application Expo native pour iOS et Android
- `infra/`: Docker Compose local, manifests Kubernetes, observabilite
- `docs/`: vision produit, architecture et roadmap

## Services

- `discovery-service`: Eureka
- `gateway-service`: Spring Cloud Gateway, JWT relay, rate limiting
- `auth-service`: OAuth2/JWT, gestion du tenant et des plans
- `user-service`: comptes employes, roles, permissions
- `ambulance-service`: flotte, disponibilite, geolocalisation
- `trip-service`: missions, dispatch, rentabilite unitaire
- `analytics-service`: profit live, KPIs et SSE
- `billing-service`: facturation CPAM/mutuelle, exports
- `payment-service`: Stripe subscriptions, webhooks, portail billing
- `notification-service`: alertes metier, email, push, web
- `ai-service`: recommandations, prediction de demande, force de vente

## Parcours SaaS

1. Essai gratuit 14 jours avec creation automatique du tenant.
2. Choix de plan Basic, Standard ou Premium via Stripe Checkout.
3. Activation des features par entitlement.
4. Dashboard patron temps reel avec profit par course, vehicule et employe.

## Execution cible

- Backend: Java 17+, Maven, Docker, Kubernetes
- Frontend: Next.js 14+, TypeScript, CSS custom + Recharts
- Mobile: Expo / React Native, TypeScript
- Infra: PostgreSQL, Redis, Kafka, Prometheus, Grafana, ELK

## Statut

Le repo contient un socle de production coherent: architecture, services principaux, frontend premium, manifests et points d'extension. Certaines integrations externes sont volontairement mockees ou simplifiees pour accelerer le lancement du produit.
