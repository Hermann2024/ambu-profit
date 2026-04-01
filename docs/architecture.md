# Architecture Produit Et Technique

## Vision

ProfitAmbu transforme une societe d'ambulance en entreprise pilotee par la marge plutot que par le simple volume de courses.

## Propositions de valeur

- Profit en temps reel par course, employe, vehicule et agence
- Dispatch intelligent limitant les trajets a vide
- Recommandations commerciales et operationnelles actionnables
- Positionnement premium moderne face aux logiciels historiques

## Domaines metier

- `Identity & Billing`: tenants, abonnements, droits et plans
- `Operations`: ambulances, equipages, courses, etat temps reel
- `Finance`: profit, couts, facturation, paiements
- `Intelligence`: prediction, suggestions, heatmaps, opportunites
- `Engagement`: notifications, UX temps reel, mobile

## Evenements Kafka

- `trip.created`
- `trip.assigned`
- `trip.started`
- `trip.completed`
- `trip.profit.updated`
- `ambulance.location.updated`
- `subscription.activated`
- `subscription.upgraded`
- `alert.generated`

## Calcul de profit live

Profit d'une course:

- revenu course
- moins cout carburant estime en fonction du trajet et du prix local
- moins cout salarial base sur duree reelle et profil equipage
- moins couts variables complements

Le `trip-service` calcule la marge unitaire. Le `analytics-service` agrège et publie un flux SSE pour le dashboard.

## UX cle

- Carte temps reel avec ambulances et zones rentables
- Cards de profit live "maintenant / jour / semaine"
- Score de rentabilite par course avec couleur de risque
- Mode force de vente: recommandations claires et orientees revenus

## Multi-tenant

- Une base PostgreSQL par service
- Isolation logique par `tenant_id`
- Gateway injectant les claims `tenant`, `plan`, `roles`

## Securite

- JWT signe
- OAuth2 pour l'authentification moderne
- Chiffrement des donnees sensibles
- Journalisation audit des actions critiques
- RGPD: retention, export et suppression logique

## Plans SaaS

- Basic 99 EUR
- Standard 199 EUR
- Premium 300 EUR

Entitlements:

- Basic: operations de base
- Standard: profit live, stats avancees, optimisation, alertes
- Premium: IA, automatisation, integrations, multi-agences
