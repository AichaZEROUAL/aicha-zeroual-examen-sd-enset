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

## 6. Service des virements : partie commande

`transfer-service` (port 8082) crée les virements et met à jour leur état avec CQRS et Event Sourcing.

**Règles métier** (vérifiées dans `TransferAggregate`) :

- le montant est strictement supérieur à 100 DH ;
- le solde du compte source couvre le montant (une méthode privée simule un solde de 10 000 DH) ;
- un virement est créé à l'état `PENDING`.

**Transitions d'état :**

| Depuis | Vers | Autorisé |
|---|---|---|
| `PENDING` | `EXECUTED`, `REJECTED`, `CANCELED` | oui |
| `EXECUTED`, `REJECTED`, `CANCELED` | tout autre état | non (états finaux) |

| Méthode | URL | Événement produit |
|---|---|---|
| POST | `/api/transfers/commands/create` | `TransferCreatedEvent` |
| PUT | `/api/transfers/commands/status/{id}` | `TransferStatusUpdatedEvent` |

### Tests

Exemple de requête de création :

```json
{ "beneficiaryId": "b0638234-1624-4aea-967a-d9243120a337", "ribSource": "007780000123456789012345",
  "montant": 500, "description": "Loyer", "type": "NORMAL" }
```

Les demandes refusées reçoivent une réponse `400` : montant de 100 DH, solde insuffisant, ou transition
interdite (`EXECUTED` vers `CANCELED`).

Événements enregistrés dans Axon Server (un virement exécuté, un virement annulé) :

![Événements des virements](docs/img/04-transfer-events.png)

Tests unitaires de l'agrégat (montant, solde, transitions), 5 sur 5 réussis.

## 7. Service des virements : partie lecture et vérification du bénéficiaire

La projection `TransferProjection` alimente la base H2 à partir des événements et répond aux requêtes.

| Méthode | URL | Réponse |
|---|---|---|
| GET | `/api/transfers/queries/all` | Liste des virements |
| GET | `/api/transfers/queries/{id}` | Un virement, ou `404` |
| GET | `/api/transfers/queries/beneficiary/{beneficiaryId}` | Virements d'un bénéficiaire |

Avant de créer un virement, `transfer-service` demande le bénéficiaire à `beneficiary-service` par le Query Bus
d'Axon, sans connaître son adresse. La requête et la réponse partagées sont dans le module `common-api`.

| Situation | Réponse |
|---|---|
| Bénéficiaire inconnu | `400` : `Beneficiaire introuvable` |
| `beneficiary-service` arrêté | `503` : `Service des beneficiaires indisponible` |

Table `TRANSFER` dans la console H2 (http://localhost:8082/h2-console, URL `jdbc:h2:mem:transfer-db`) :

![Virements dans H2](docs/img/05-transfer-h2.png)

## 8. Assistant conversationnel : serveurs MCP

Les deux services métier exposent leur partie lecture comme serveurs MCP (Spring AI, transport Streamable HTTP).
Les outils passent par le Query Bus et ne permettent aucune écriture.

| Serveur MCP | Outils |
|---|---|
| http://localhost:8081/mcp | `getAllBeneficiaries`, `getBeneficiaryById` |
| http://localhost:8082/mcp | `getAllTransfers`, `getTransferById`, `getTransfersByBeneficiary` |

## 9. Assistant conversationnel : chat-bot-service

`chat-bot-service` (port 8083) est le client MCP des deux services métier. Il utilise Spring AI avec le modèle
OpenAI `gpt-4o-mini` et garde la mémoire de la conversation. Le modèle choisit les outils à appeler.

La clé est lue dans un fichier `.env` à la racine du projet, qui n'est pas versionné :

```
OPENAI_API_KEY=votre-cle
```

`beneficiary-service` et `transfer-service` doivent être démarrés avant le chat-bot.

| Méthode | URL |
|---|---|
| GET | `/api/chat?question=...&conversationId=...` |

Exemple de question qui interroge les deux services :

![Réponse du chat-bot](docs/img/06-chat-bot.png)

## 10. Services techniques : configuration, découverte et passerelle

| Service | Port | Rôle |
|---|---|---|
| `config-service` | 8888 | Configuration centralisée (`config-service/src/main/resources/config`) |
| `discovery-service` | 8761 | Annuaire Eureka |
| `gateway-service` | 8080 | Point d'entrée unique (Spring Cloud Gateway réactif) |

Chaque micro-service ne garde localement que son nom et l'adresse du `config-service`. La clé OpenAI reste
dans le fichier `.env`.

**Ordre de démarrage :** Axon Server, `config-service`, `discovery-service`, `beneficiary-service`,
`transfer-service`, `chat-bot-service`, puis `gateway-service`. Après le démarrage, la passerelle peut mettre
quelques dizaines de secondes à découvrir les services (`503` pendant ce délai).

Services inscrits dans Eureka (http://localhost:8761) :

![Tableau de bord Eureka](docs/img/07-eureka.png)

**Routes de la passerelle :**

| Chemin sur le port 8080 | Service |
|---|---|
| `/api/beneficiaries/**` | `beneficiary-service` |
| `/api/transfers/**` | `transfer-service` |
| `/api/chat/**` | `chat-bot-service` |

La passerelle autorise les appels du frontend Angular (CORS, `http://localhost:4200`).

Liste des bénéficiaires obtenue par la passerelle (`http://localhost:8080/api/beneficiaries/queries/all`) :

![Réponse via la passerelle](docs/img/08-gateway.png)

## 11. Interface web (Angular)

Le dossier `frontend` contient une application Angular 21 avec Bootstrap, qui s'adapte aux écrans mobiles.
Elle appelle uniquement la passerelle (`http://localhost:8080`) et tourne sur http://localhost:4200
(`npm install` puis `npm start`).

**Bénéficiaires :** liste, ajout, modification et suppression.

![Écran des bénéficiaires](docs/img/09-web-beneficiaries.png)

**Virements :** création et changement d'état. Les actions ne sont proposées que pour un virement `PENDING`.

![Écran des virements](docs/img/10-web-transfers.png)

**Assistant :** conversation avec le chat-bot.

![Écran de l'assistant](docs/img/11-web-chat.png)

Les erreurs métier (RIB invalide, montant, solde insuffisant) sont affichées à l'écran. Tests Angular :
4 sur 4 réussis.

## 12. Sécurité du système distribué (proposition)

Cette section répond à la question 9. Il s'agit d'une **proposition, non implémentée** à ce stade.

La solution repose sur **Keycloak** comme serveur d'identité, avec les standards **OAuth2** et **OpenID Connect
(OIDC)**. Aucun micro-service ne gère de mot de passe : Keycloak authentifie les utilisateurs et délivre des
jetons **JWT** signés, que les services vérifient.

### Organisation dans Keycloak

| Élément | Proposition |
|---|---|
| Port | 8180 (le 8080 est utilisé par la passerelle) |
| Realm | `ebank` |
| Client `ebank-web` | Application Angular, client public, flux *Authorization Code* avec PKCE |
| Client `ebank-services` | Appels de service à service sans utilisateur, flux *Client Credentials* avec secret |
| Rôles | `CLIENT` (client de la banque), `ADMIN` (agent de la banque) |

### Authentification

```mermaid
sequenceDiagram
    participant U as Utilisateur (Angular)
    participant K as Keycloak
    participant G as gateway-service
    participant S as Micro-service
    U->>K: Connexion (identifiant et mot de passe)
    K-->>U: Access token et refresh token (JWT)
    U->>G: Requête avec l'access token (en-tête Authorization)
    G->>G: Vérification de la signature et de l'expiration
    G->>S: Requête avec le même jeton
    S->>S: Vérification du jeton et du rôle
    S-->>U: Réponse (ou 401 / 403)
```

- **Access token** de courte durée (par exemple 5 minutes), envoyé à chaque requête.
- **Refresh token** de durée plus longue, pour obtenir un nouvel access token sans ressaisir le mot de passe.
- Les services vérifient la signature avec la clé publique de Keycloak, sans l'appeler à chaque requête.

**Côté Angular :** `keycloak-js` pour la connexion, une garde de route pour protéger les écrans et un
intercepteur HTTP qui ajoute le jeton aux appels.

**Côté Spring :** `spring-boot-starter-oauth2-resource-server` dans la passerelle et dans chaque service, avec
l'adresse du realm dans la configuration centralisée :

```properties
spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/ebank
```

### Contrôle des accès

Les rôles sont lus dans le jeton et vérifiés par Spring Security (`@PreAuthorize`). Le contrôle est fait dans la
passerelle **et** dans chaque service, pour qu'un appel qui contourne la passerelle soit aussi refusé.

| Opération | `CLIENT` | `ADMIN` |
|---|---|---|
| Consulter les bénéficiaires et les virements | les siens | tous |
| Ajouter, modifier, supprimer un bénéficiaire | les siens | non |
| Créer ou annuler un virement | les siens | non |
| Exécuter ou rejeter un virement | non | oui |
| Utiliser l'assistant | sur ses données | oui |

Pour limiter un client à ses propres données, il faudra ajouter son identifiant (le champ `sub` du jeton) aux
bénéficiaires et aux virements, et filtrer les requêtes avec cette valeur.

**Assistant et MCP :** `chat-bot-service` transmet le jeton de l'utilisateur aux serveurs MCP, et les adresses
`/mcp` exigent un jeton. L'assistant ne voit ainsi que ce que l'utilisateur a le droit de voir. Les outils
restent en lecture seule.

### Protection des communications

| Liaison | Protection |
|---|---|
| Navigateur vers passerelle et Keycloak | HTTPS (TLS) |
| Entre micro-services (HTTP, MCP) | TLS, avec certificats des deux côtés (mTLS) |
| Micro-services vers Axon Server | TLS et jeton d'accès Axon Server, mode développement désactivé |
| Accès à `config-service` et `discovery-service` | Authentification et réseau interne |
| Réseau | Seuls la passerelle, le frontend et Keycloak sont exposés |

L'identité de l'utilisateur ne suit pas automatiquement les messages Axon : elle sera ajoutée dans les
métadonnées des commandes et des requêtes, puis vérifiée par des intercepteurs.

### Autres mesures

- Secrets (clé OpenAI, secret du client Keycloak) dans des variables d'environnement, jamais dans Git.
- CORS limité à l'adresse du frontend (déjà en place sur la passerelle).
- Console H2 désactivée en production.
- Journalisation des accès refusés. Les événements d'Axon Server gardent déjà l'historique des opérations métier.
