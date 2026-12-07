# Examen Systèmes Distribués : e-banking avec CQRS et Event Sourcing

Preuve de concept d'une application web permettant aux clients d'une banque de gérer leurs bénéficiaires
et leurs virements depuis le Web ou un mobile. Architecture micro-services avec Spring Boot, Spring Cloud,
Axon Framework et Axon Server, données stockées dans H2.

## 1. Projet Maven et Axon Server

Le projet parent Maven (`pom.xml`) fixe les versions communes. Les modules (un par micro-service)
sont ajoutés étape par étape.

| Technologie | Version |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.7 |
| Spring Cloud | 2025.0.0 |
| Axon Framework | 4.12.1 |
| Axon Server | 2024.2.24 |

### Déploiement d'Axon Server

Axon Server joue deux rôles : **Event Store** (il stocke les événements) et **bus** qui route les commandes,
les événements et les requêtes. Il est lancé avec Docker (`docker-compose.yml`) :

```
docker compose up -d
```

| Port | Usage |
|---|---|
| 8024 | Console web : http://localhost:8024 |
| 8124 | gRPC, utilisé par les micro-services |

La version est épinglée (`2024.2.24`) : les versions récentes d'Axon Server demandent un enregistrement
(essai limité à 12 h), ce qui n'est pas adapté à un projet de TP.

![Console Axon Server](docs/img/01-axon-server.png)

## 2. Architecture technique

![Architecture technique](docs/img/architecture.png)

- Chaque micro-service métier sépare l'écriture (commandes, agrégat, événements) de la lecture (projection, requêtes).
- Axon Server joue le rôle d'Event Store et de broker de messages.
- Le chat-bot n'accède qu'à la partie lecture des services métier, via le protocole MCP.
- Les clients passent uniquement par la passerelle API.

## 3. Diagramme de classes global

![Diagramme de classes](docs/img/class-diagram.png)

- Un bénéficiaire peut recevoir plusieurs virements. Le virement le référence par `beneficiaryId`.
- Un virement est créé à l'état `PENDING`, puis passe à `EXECUTED`, `REJECTED` ou `CANCELED`, qui sont des états finaux.

## 4. Service des bénéficiaires : partie commande

`beneficiary-service` (port 8081) applique CQRS et Event Sourcing. La partie commande reçoit les demandes,
vérifie les règles métier dans `BeneficiaryAggregate` et enregistre des événements dans Axon Server.
La validité du RIB (24 chiffres) est contrôlée par une méthode privée qui simule le service REST de validation.

| Méthode | URL | Événement produit |
|---|---|---|
| POST | `/api/beneficiaries/commands/create` | `BeneficiaryCreatedEvent` |
| PUT | `/api/beneficiaries/commands/update/{id}` | `BeneficiaryUpdatedEvent` |
| DELETE | `/api/beneficiaries/commands/delete/{id}` | `BeneficiaryDeletedEvent` |

### Tests

Exemple de requête de création :

```json
{ "nom": "Alami", "prenom": "Sara", "rib": "007780000123456789012345", "type": "PHYSIQUE" }
```

Avec un RIB invalide, l'API répond `400` : `{"error":"RIB invalide : 24 chiffres attendus"}`.

Événements enregistrés dans Axon Server après une création, une modification et une suppression :

![Événements des bénéficiaires](docs/img/02-beneficiary-events.png)

Tests unitaires de l'agrégat (création, RIB invalide, suppression), 3 sur 3 réussis.

## 5. Service des bénéficiaires : partie lecture

La projection `BeneficiaryProjection` consomme les événements, met à jour la base H2 et répond aux requêtes
envoyées par le Query Bus. La base étant en mémoire, elle est reconstruite à chaque démarrage en rejouant
les événements conservés par Axon Server.

| Méthode | URL | Réponse |
|---|---|---|
| GET | `/api/beneficiaries/queries/all` | Liste des bénéficiaires |
| GET | `/api/beneficiaries/queries/{id}` | Un bénéficiaire, ou `404` |

Table `BENEFICIARY` dans la console H2 (http://localhost:8081/h2-console, URL `jdbc:h2:mem:beneficiary-db`) :

![Bénéficiaires dans H2](docs/img/03-beneficiary-h2.png)
