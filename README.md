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

```
mvn clean validate
```

![Build Maven](docs/img/01-build-maven.png)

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

![Console Axon Server](docs/img/02-axon-server.png)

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
