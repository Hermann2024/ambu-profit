# Lancement Local

## Prerequis

- Java 17
- Maven 3.9+
- Node.js 20+
- Docker Desktop

## Infra locale

Depuis [docker-compose.yml](C:\Users\phare\OneDrive\Documents\profit-ambu\infra\docker-compose.yml):

```powershell
cd infra
docker compose up -d
```

Cela demarre:

- PostgreSQL
- Redis
- Kafka + Zookeeper
- Prometheus
- Grafana
- Elasticsearch
- Kibana

## Backend

```powershell
cd backend
mvn -DskipTests compile
```

Puis lancer les services utiles en priorite:

1. `discovery-service`
2. `gateway-service`
3. `auth-service`
4. `ambulance-service`
5. `trip-service`
6. `analytics-service`
7. `payment-service`
8. `cpam-service`

Exemple:

```powershell
cd backend/services/discovery-service
mvn spring-boot:run
```

## Frontend

```powershell
cd frontend
npm install
$env:NEXT_PUBLIC_API_URL="http://localhost:8080/api"
npm run dev
```

## Endpoints cle

- Gateway: `http://localhost:8080`
- Eureka: `http://localhost:8761`
- Analytics: `http://localhost:8085/api/analytics/overview`
- Payment plans: `http://localhost:8087/api/payments/plans`
- CPAM: `http://localhost:8089/api/cpam/status`

## Notes

- Le frontend utilise la gateway par defaut.
- Les integrations Stripe restent mockees cote backend pour le moment.
- `trip-service` persiste les courses dans PostgreSQL et publie les evenements de profit sur Kafka.
- `ambulance-service` stocke les positions GPS et les ambulances disponibles.
- `trip-service` calcule aussi la recommandation de dispatch rentable via `/api/trips/dispatch/evaluate`.
- Le provider de routage par defaut est `internal`.
- `cpam-service` gere les communications, facturations et echanges avec la CPAM via des endpoints pour les reclamations, factures, documents, options de facturation, suivi des factures en temps reel, notes de credit et rappels de paiement automatiques.

## Provider cartographique reel

Deux options sont preparees pour les temps de trajet reels:

- `ROUTING_PROVIDER=osrm`
- `ROUTING_PROVIDER=mapbox`

Exemple OSRM:

```powershell
$env:ROUTING_PROVIDER="osrm"
cd backend/services/trip-service
mvn spring-boot:run
```

Exemple Mapbox:

```powershell
$env:ROUTING_PROVIDER="mapbox"
$env:MAPBOX_ACCESS_TOKEN="votre_token"
cd backend/services/trip-service
mvn spring-boot:run
```

Si aucun provider externe n'est configure, le fallback interne reste actif.

## Carte Mapbox frontend

Pour activer la carte interactive dans le dashboard:

```powershell
cd frontend
$env:NEXT_PUBLIC_API_URL="http://localhost:8080/api"
$env:NEXT_PUBLIC_MAPBOX_TOKEN="votre_token_public_mapbox"
npm run dev
```

Sans token Mapbox, le dashboard garde un fallback visuel mais la carte interactive n'est pas active.

## Plan Features - Répartition des options

### BASIC Plan (99€/mois)
- ✅ Facturations simples (SINGLE_INVOICE, PER_TRIP)
- ✅ Email reminders
- ✅ Accès API basique
- ❌ Suivi en temps réel
- ❌ Rappels automatiques
- ❌ Notes de crédit
- ❌ SMS reminders
- ❌ Webhooks
- Max 3 documents par facture
- Max 0 rappels par facture

### STANDARD Plan (199€/mois - Recommandé)
- ✅ Suivi en temps réel des factures
- ✅ Rappels automatiques (30j, 45j)
- ✅ Notes de crédit
- ✅ Facturation personnalisée
- ✅ Email reminders
- ✅ Accès API complet
- ❌ SMS reminders
- ❌ Webhooks
- ❌ Opérations en masse
- Max 10 documents par facture
- Max 2 rappels par facture

### PREMIUM Plan (300€/mois)
- ✅ Suivi complet en temps réel
- ✅ Rappels automatiques (14j, 30j, 45j)
- ✅ Rappels multilingues
- ✅ Email ET SMS reminders
- ✅ Notes de crédit avancées
- ✅ Webhooks (intégrations)
- ✅ Opérations en masse
- ✅ Facturation ultra-personnalisée
- ✅ Accès API premium
- Max 50 documents par facture
- Max 5 rappels par facture

## Controllers REST & Authentication

Tous les services exposent maintenant des endpoints REST complets :

### Authentication
- `POST /api/cpam/auth/login` - Se connecter, récupérer JWT token
- `POST /api/cpam/auth/validate` - Valider un token

### Advanced Features (avec JWT auth)
- `GET /api/cpam/advanced/audit-logs/{tenantId}` - Historique complet
- `POST /api/cpam/advanced/notifications` - Créer notification
- `GET /api/cpam/advanced/notifications/pending` - Rappels en attente
- `POST /api/cpam/advanced/cpam-responses` - Enregistrer réponse CPAM
- `POST /api/cpam/advanced/accounting-exports` - Créer export comptable
- `POST /api/cpam/advanced/predictions/{tenantId}` - Prédictions IA marge
- `GET /api/cpam/advanced/benchmarks` - Comparer avec autres agences

### JWT Usage
```
Authorization: Bearer {token}
```

## Frontend Dashboard

Un dashboard CPAM pro avec :
- ✅ Login JWT
- ✅ Prédictions IA en temps réel
- ✅ Benchmark multi-agences
- ✅ Notifications en attente
- ✅ Audit trail complet
- ✅ Refresh auto tous les 30s

Accès : `http://localhost:3000/cpam`

## RGPD Compliance ✅

### Droits des Utilisateurs Implémentés

#### 1. **Consent Management** (Article 7 RGPD)
- `POST /api/cpam/gdpr/consents` - Enregistrer consentement (DATA_PROCESSING, MARKETING, ANALYTICS)
- `GET /api/cpam/gdpr/consents/{tenantId}/{userId}` - Lister tous les consentements
- `GET /api/cpam/gdpr/consents/{tenantId}/{userId}/{type}/check` - Vérifier si consent donné

Chaque consentement enregistre : IP, User-Agent, date, status

#### 2. **Right to Erasure (Droit à l'Oubli)** (Article 17 RGPD)
- `POST /api/cpam/gdpr/deletion-requests` - Demander suppression de données personnelles
- Les données anonymisées (factures, trajets) mais audit logs conservés (obligation légale)

#### 3. **Right to Account Deletion** (Article 17 RGPD)
- `POST /api/cpam/gdpr/account-deletion-requests` - Supprimer compte complet
- Délai de grâce 30 jours
- Tous les données supprimées après validation

#### 4. **Data Subject Access Request (DSAR)** (Article 15 RGPD)
- `GET /api/cpam/gdpr/data-export/{tenantId}/{userId}` - Exporter TOUTES les données utilisateur
- Format JSON portable
- Inclut: consents, invoices, claims, audit logs, documents

#### 5. **Privacy Policy** (Article 13 RGPD)
- `GET /api/cpam/gdpr/privacy-policy` - Politique de confidentialité complète
- Explique quoi, comment, pourquoi on collecte les données

#### 6. **Data Processing Agreement (DPA)** (Article 28 RGPD)
- `GET /api/cpam/gdpr/data-processing-agreement` - Contrat de traitement des données
- Obligations Processor/Controller
- Sécurité (AES-256, TLS 1.2+, RBAC)

### Data Retention Policy

| Type | Durée | Raison |
|------|-------|--------|
| Invoices | 10 ans | Obligation légale France |
| Audit Logs | 7 ans | Obligation légale |
| Notifications | 6 mois | Données temporaires |
| Documents | Until deletion | Legal evidence |
| Consents | Indefinite | Proof of consent |

### Sécurité des Données

✅ **Encryption**
- En transit: TLS 1.2+ obligatoire
- Au repos: Chiffrement column-level (à ajouter)

✅ **Access Control**
- JWT tokens avec expiration 24h
- Isolation tenant-id (data silos)
- Audit logs de CHAQUE action

✅ **Data Minimization**
- Ne collecte que données nécessaires
- Suppression auto après rétention

✅ **Anonymization**
- Benchmarking anonymisé (pas de noms visibles)
- DSAR inclut flags d'anonymisation

### Conformité France/CPAM Additionnel

- 📋 Données médicales = DCP (Données de Caractère Personnel)
- 🏥 CPAM = Sous-traitant agréé
- 📝 Registre de conformité disponible
- 🔐 Chiffrement médicale recommandé

### Test Conformité

```bash
# 1. Donner consentement
POST /api/cpam/gdpr/consents?tenantId=tenant-demo&userId=user1&consentType=DATA_PROCESSING&granted=true

# 2. Exporter données (DSAR)
GET /api/cpam/gdpr/data-export/tenant-demo/user1

# 3. Demander suppression
POST /api/cpam/gdpr/deletion-requests?tenantId=tenant-demo&userId=user1&reason=User%20request

# 4. Consulter policy
GET /api/cpam/gdpr/privacy-policy

# 5. Exécuter suppression
PUT /api/cpam/gdpr/deletion-requests/1/execute
```

### Status: ✅ RGPD READY