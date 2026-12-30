<div align="center">

# EBank

**Une application bancaire en microservices, avec un assistant IA local**

Java 21 · Spring Boot 4.2 · Spring Cloud · Spring AI 2.1 · Angular 22 · Ollama

[Architecture](#architecture) · [Démarrage](#demarrage) · [API](#api) · [Agent IA](#agent) · [Interface Angular](#angular) · [Démonstration](#demo)

</div>

> **« Quels sont les comptes du client 1 ? »**
>
> Dans **Accounts**, la colonne *Customer ID* permet de retrouver les comptes du client. Dans **Bot**, la même question peut être posée en français. L’agent consulte le service bancaire et Angular affiche la réponse au fur et à mesure.

![Deux comptes du client 1 affichés dans le chatbot Angular](img_102.png)

**Projet universitaire · Omar ISMAILI**

Les captures montrent les étapes du développement avec des données de démonstration. Les identifiants et les soldes des comptes changent à chaque démarrage du service bancaire.

<a id="architecture"></a>

## Architecture

Le navigateur passe par une seule adresse, `localhost:9999`. La Gateway consulte le registre Eureka pour retrouver les services. Discord et Telegram communiquent directement avec le bot.

```mermaid
flowchart TD
    UI["Angular · 4200"] -->|HTTP| GW["API Gateway · 9999"]
    GW -.->|Découverte| REG["Eureka · 8761"]
    GW -->|/EBANK-BOT| BOT["Agent Spring AI · 8088"]
    MSG["Discord · Telegram"] --> BOT
    GW -->|/EBANK-SERVICE| ACC["Comptes · 8057"]
    GW -->|/CUSTOMER-SERVICE| CLI["Clients · 8056"]
    BOT <-->|Génération| LLM["Ollama · 11434"]
    BOT -->|MCP| ACC
    BOT -->|MCP| CLI
    ACC -->|OpenFeign| CLI
    ACC --> DBA[("H2 · comptes")]
    CLI --> DBC[("H2 · clients")]
    classDef edge fill:#e0f2fe,stroke:#0369a1,color:#0c4a6e
    classDef ai fill:#ede9fe,stroke:#7c3aed,color:#4c1d95
    classDef data fill:#dcfce7,stroke:#15803d,color:#14532d
    class GW,REG edge
    class BOT,LLM ai
    class ACC,CLI,DBA,DBC data
```

| Module | Port | Responsabilité |
| --- | ---: | --- |
| [discovery-service](discovery-service/) | 8761 | Enregistrer les services et publier leurs adresses |
| [customer-service](customer-service/) | 8056 | Créer et consulter les clients |
| [ebank-service](ebank-service/) | 8057 | Gérer les comptes et retrouver leur titulaire |
| [gateway-service](gateway-service/) | 9999 | Router les requêtes du navigateur et gérer le CORS |
| [ebank-bot](ebank-bot/) | 8088 | Relier le modèle local, les outils métier et les conversations |
| [angular-front](angular-front/) | 4200 | Afficher les comptes, les clients et le chatbot |

<a id="demarrage"></a>

## Démarrage local

**Prérequis** — JDK 21, Node.js 26 et npm 11 pour Angular. Chaque service Java possède son propre wrapper Maven. Les commandes ci-dessous utilisent PowerShell depuis la racine du dépôt.

### 1. Lancer les services

Ouvrir un terminal par ligne, dans cet ordre. Attendre le démarrage de chaque application. Vérifier que `CUSTOMER-SERVICE` apparaît dans [Eureka](http://localhost:8761) avant de lancer le service des comptes.

```powershell
.\discovery-service\mvnw.cmd -f discovery-service/pom.xml spring-boot:run
.\customer-service\mvnw.cmd -f customer-service/pom.xml spring-boot:run
.\ebank-service\mvnw.cmd -f ebank-service/pom.xml spring-boot:run
.\gateway-service\mvnw.cmd -f gateway-service/pom.xml spring-boot:run
```

Une fois les services enregistrés, ouvrir [la liste des clients](http://localhost:9999/CUSTOMER-SERVICE/customers) et [la liste des comptes](http://localhost:9999/EBANK-SERVICE/accounts). Au premier lancement, les deux services créent **3 clients et 6 comptes**, soit deux comptes par client.

### 2. Ouvrir l’interface Angular

```powershell
cd angular-front
npm ci
npm start
```

Les pages [Customers](http://localhost:4200/customers) et [Accounts](http://localhost:4200/accounts) fonctionnent indépendamment de l’agent IA. Pour tester uniquement la consultation, ces deux étapes suffisent.

### 3. Activer le chatbot

Démarrer Ollama, puis télécharger le modèle configuré dans [application.properties](ebank-bot/src/main/resources/application.properties).

```powershell
ollama pull qwen3:4b-instruct
ollama list
```

Le module `ebank-bot` initialise aussi Discord et Telegram au démarrage. Dans IntelliJ, ouvrir **Run → Edit Configurations → EbankBotApplication → Environment variables** et renseigner les deux variables suivantes dans la configuration locale.

| Variable | Origine |
| --- | --- |
| `DISCORD_TOKEN` | Jeton du bot créé dans le portail développeur Discord |
| `TELEGRAM_TOKEN` | Jeton du bot créé avec BotFather |

Lancer **EbankBotApplication** dans IntelliJ. Si les deux variables sont déjà définies dans le terminal, utiliser la commande suivante depuis la racine du dépôt.

```powershell
.\ebank-bot\mvnw.cmd -f ebank-bot/pom.xml spring-boot:run
```

Ouvrir [Bot](http://localhost:4200/bot) et saisir **« Donne-moi la liste des clients. »** Le modèle fonctionne localement. Discord et Telegram nécessitent une connexion Internet.

> [!WARNING]
> Utiliser uniquement des données fictives et un espace de test privé. Les outils permettent aussi de créer des clients et des comptes. L’identifiant de conversation sépare les historiques, sans vérifier les droits d’accès aux données. Garder les jetons hors du dépôt et des captures.

---

<a id="api"></a>

## Partie 1 · Microservices et API REST

### 1.1 Clients et comptes

Chaque service possède sa propre base H2 en mémoire. Un compte conserve le champ `customerId`. Lors de la consultation d’un compte précis, [EbankService](ebank-service/src/main/java/net/ismaili/ebankservice/services/EbankService.java) récupère le client avec OpenFeign et le place dans le champ `customer`, marqué `@Transient`.

| Méthode | Chemin via la Gateway | Résultat |
| --- | --- | --- |
| GET | `/CUSTOMER-SERVICE/customers` | Liste des clients |
| GET | `/CUSTOMER-SERVICE/customers/{id}` | Fiche d’un client |
| POST | `/CUSTOMER-SERVICE/customers` | Création d’un client |
| GET | `/EBANK-SERVICE/accounts` | Liste des comptes avec les identifiants des titulaires |
| GET | `/EBANK-SERVICE/accounts/{id}` | Détail du compte avec son titulaire |
| POST | `/EBANK-SERVICE/accounts` | Création d’un compte avec un UUID et une date |

**Comparer la liste et le détail** — La première requête fournit un identifiant de compte valide pour la seconde.

```powershell
$gateway = "http://localhost:9999"
$accounts = Invoke-RestMethod "$gateway/EBANK-SERVICE/accounts"
$accounts | Format-Table id, type, balance, customerId
Invoke-RestMethod "$gateway/EBANK-SERVICE/accounts/$($accounts[0].id)" | ConvertTo-Json -Depth 4
```

#### Clients · Entité, accès aux données et test REST · 6 captures

**Entité Customer**

![Entité Customer](img.png)

**Dépôt CustomerRepository**

![Dépôt CustomerRepository](img_1.png)

**Service de gestion des clients**

![Service de gestion des clients](img_2.png)

**Contrôleur REST des clients**

![Contrôleur REST des clients](img_3.png)

**Configuration de la base clients**

![Configuration de la base clients](img_11.png)

**Test de consultation des clients**

![Test de consultation des clients](img_4.png)

#### Comptes · Modèle, persistance et tests REST · 7 captures

**Entité BankAccount et identifiant du client**

![Entité BankAccount et identifiant du client](img_5.png)

**Dépôt des comptes**

![Dépôt des comptes](img_6.png)

**Service bancaire**

![Service bancaire](img_7.png)

**Contrôleur REST des comptes**

![Contrôleur REST des comptes](img_8.png)

**Configuration du service bancaire**

![Configuration du service bancaire](img_12.png)

**Test de consultation des comptes**

![Test de consultation des comptes](img_9.png)

**Recherche par identifiant**

![Recherche par identifiant](img_10.png)

### 1.2 Du routage statique à la découverte dynamique

Le premier test utilisait des adresses fixes. La [Gateway actuelle](gateway-service/src/main/java/net/ismaili/gatewayservice/GatewayServiceApplication.java) crée ses routes à partir des services enregistrés dans Eureka. Pour une requête vers `/CUSTOMER-SERVICE/customers`, elle utilise le premier segment pour choisir le service et transmet `/customers` à celui-ci.

#### Première étape · Routage statique · 4 captures

**Déclaration des routes statiques**

![Déclaration des routes statiques](img_13.png)

**Configuration de la Gateway**

![Configuration de la Gateway](img_14.png)

**Accès aux comptes via la Gateway**

![Accès aux comptes via la Gateway](img_15.png)

**Accès aux clients via la Gateway**

![Accès aux clients via la Gateway](img_16.png)

#### Eureka · Enregistrement et routage dynamique · 6 captures

**Activation du serveur Eureka**

![Activation du serveur Eureka](img_17.png)

**Configuration du registre**

![Configuration du registre](img_18.png)

**Tableau de bord Eureka**

![Tableau de bord Eureka](img_19.png)

**Découverte des routes**

![Découverte des routes](img_21.png)

**Route dynamique des comptes**

![Route dynamique des comptes](img_22.png)

**Route dynamique des clients**

![Route dynamique des clients](img_23.png)

### 1.3 Communication et tolérance aux pannes

[CustomerRestClient](ebank-service/src/main/java/net/ismaili/ebankservice/feign/CustomerRestClient.java) déclare l’appel à `customer-service`. Si cet appel échoue, le circuit breaker Resilience4j utilise `getDefaultCustomer`. La réponse conserve l’identifiant demandé et affiche `no name` comme nom de secours.

#### OpenFeign · Du compte au titulaire · 3 captures

**Interface CustomerRestClient**

![Interface CustomerRestClient](img_20.png)

**Appel du service client depuis le service bancaire**

![Appel du service client depuis le service bancaire](img_24.png)

**Détail du compte et informations du titulaire**

![Détail du compte et informations du titulaire](img_25.png)

#### Resilience4j · Simulation d’une indisponibilité · 2 captures

**Configuration du circuit breaker et de la méthode de secours**

![Configuration du circuit breaker et de la méthode de secours](img_26.png)

**Réponse avec le client de secours**

![Réponse avec le client de secours](img_27.png)

---

<a id="agent"></a>

## Partie 2 · Agent IA et messagerie

### 2.1 Comment le bot retrouve les comptes d’un client

[EbankAIAgent](ebank-bot/src/main/java/net/ismaili/ebankbot/agents/EbankAIAgent.java) utilise le `ChatClient` de Spring AI. Le modèle Qwen3 choisit un outil en fonction de la question. Le protocole **MCP** (*Model Context Protocol*) permet à l’agent d’appeler les méthodes Java exposées par les deux services.

```mermaid
sequenceDiagram
    participant U as Utilisateur
    participant A as Agent Spring AI
    participant Q as Qwen3
    participant S as Service des comptes
    U->>A: Quels sont les comptes du client 1 ?
    A->>Q: Question, historique et outils disponibles
    Q-->>A: Demande de la liste des comptes
    A->>S: Appel MCP de getAllBankAccounts()
    S-->>A: Comptes avec customerId
    A->>Q: Résultat de l’outil
    Q-->>A: Tableau des comptes du client 1
    A-->>U: Réponse
```

| Serveur MCP | Outils de consultation | Outil de création |
| --- | --- | --- |
| `localhost:8056/mcp` | `getAllCustomers`, `findCustomerById` | `saveCustomer` |
| `localhost:8057/mcp` | `getAllBankAccounts`, `getBankAccountById` | `saveBankAccount` |

Les deux adresses MCP sont configurées directement dans le bot. Le modèle reçoit le résultat des outils pour rédiger sa réponse. Pour vérifier une création, consulter ensuite la liste via l’API REST.

#### Clients · Exposition et appel des outils MCP · 6 captures

**Méthodes exposées par le service client**

![Méthodes exposées par le service client](img_33.png)

**Branchement des outils sur le client Spring AI**

![Branchement des outils sur le client Spring AI](img_35.png)

**Consultation de la liste initiale**

![Consultation de la liste initiale](img_36.png)

**Demande de création d’un client**

![Demande de création d’un client](img_39.png)

**Vérification après ajout**

![Vérification après ajout](img_40.png)

**Recherche d’un client par identifiant**

![Recherche d’un client par identifiant](img_41.png)

#### Comptes · Consultation et création via MCP · 3 captures

**Outils MCP du service bancaire**

![Outils MCP du service bancaire](img_47.png)

**Consultation des comptes**

![Consultation des comptes](img_48.png)

**Demande de création d’un compte**

![Demande de création d’un compte](img_49.png)

### 2.2 Consignes et mémoire

Le message système demande des réponses courtes et des tableaux compacts. Dans le test hors contexte, une demande de recette reçoit la réponse **« JE NE SAIS PAS »**.

La mémoire conserve les échanges en RAM jusqu’au redémarrage du bot. Chaque interface construit sa propre clé de conversation.

| Interface | Clé de conversation | Réponse |
| --- | --- | --- |
| [Web](ebank-bot/src/main/java/net/ismaili/ebankbot/controllers/EbankChatBotController.java) | `web-{sessionId}` | Complète ou progressive |
| [Discord](ebank-bot/src/main/java/net/ismaili/ebankbot/discord/DiscordBot.java) | `discord-{userId}-{channelId}` | Dans le salon d’origine |
| [Telegram](ebank-bot/src/main/java/net/ismaili/ebankbot/telegram/TelegramBot.java) | `telegram-{userId}-{chatId}` | Dans la discussion d’origine |

Pour tester la mémoire, envoyer deux messages dans la même session en conservant le cookie HTTP. Par exemple, demander **« Affiche le client 2 »**, puis **« Quelle est son adresse e-mail ? »**.

#### Web · Contrôleur, mémoire et passage par la Gateway · 4 captures

**Premier contrôleur du chatbot**

![Premier contrôleur du chatbot](img_30.png)

**Ajout de la mémoire conversationnelle**

![Ajout de la mémoire conversationnelle](img_31.png)

**Test sur plusieurs messages**

![Test sur plusieurs messages](img_32.png)

**Accès au chatbot via la Gateway**

![Accès au chatbot via la Gateway](img_50.png)

#### Consignes · Comparaison de deux questions · 3 captures

**Définition du message système**

![Définition du message système](img_43.png)

**Question liée aux données bancaires**

![Question liée aux données bancaires](img_45.png)

**Question hors contexte**

![Question hors contexte](img_42.png)

### 2.3 Discord et Telegram

Le contrôleur Discord ignore les messages des bots pour éviter les réponses en boucle. Telegram utilise le *long polling*, traite les messages texte et affiche un indicateur de saisie pendant la préparation de la réponse.

Dans cette configuration, l’ajout de Telegram a provoqué un conflit lié à Jersey. La propriété `eureka.client.jersey.enabled=false` désactive Jersey pour le client Eureka tout en conservant la découverte des services.

#### Discord · Réception, historique et réponses · 3 captures

**Traitement des messages Discord**

![Traitement des messages Discord](img_52.png)

**Adaptation de la clé de conversation**

![Adaptation de la clé de conversation](img_54.png)

**Conversation de test dans un salon Discord**

![Conversation de test dans un salon Discord](img_51.png)

#### Telegram · Enregistrement du bot et échanges · 5 captures

**Configuration des variables de messagerie et de Jersey**

![Configuration des variables de messagerie et de Jersey](img_56.png)

**Enregistrement du bot au démarrage**

![Enregistrement du bot au démarrage](img_57.png)

**Lecture du texte et construction de la clé de conversation**

![Lecture du texte et construction de la clé de conversation](img_58.png)

**Envoi de la réponse et indicateur de saisie**

![Envoi de la réponse et indicateur de saisie](img_59.png)

**Conversation de test sur Telegram**

![Conversation de test sur Telegram](img_55.png)

---

<a id="angular"></a>

## Partie 3 · Interface Angular

### 3.1 Navigation

La [barre de navigation](angular-front/src/app/app.html) utilise `RouterLink`. Angular charge le composant choisi dans `RouterOutlet` selon les [routes](angular-front/src/app/app.routes.ts). Bootstrap fournit la mise en page et le menu repliable.

| Page | Composant | Action |
| --- | --- | --- |
| [Accounts](http://localhost:4200/accounts) | [Accounts](angular-front/src/app/accounts/) | Comparer les soldes, les types et les titulaires |
| [Customers](http://localhost:4200/customers) | [Customers](angular-front/src/app/customers/) | Retrouver un client par son identifiant dans le tableau |
| [Bot](http://localhost:4200/bot) | [BotUi](angular-front/src/app/bot-ui/) | Poser une question et lire la réponse en Markdown |

#### Angular · Installation et barre de navigation · 5 captures

**Arborescence du projet Angular**

![Arborescence du projet Angular](img_61.png)

**Import de Bootstrap et de ses icônes**

![Import de Bootstrap et de ses icônes](img_62.png)

**Activation du JavaScript de Bootstrap**

![Activation du JavaScript de Bootstrap](img_65.png)

**Structure de la barre de navigation**

![Structure de la barre de navigation](img_63.png)

**Menu déplié sur petit écran**

![Menu déplié sur petit écran](img_64.png)

#### Routage · Création des vues et liens de navigation · 7 captures

**Création du composant Accounts**

![Création du composant Accounts](img_68.png)

**Route des comptes**

![Route des comptes](img_67.png)

**Navigation avec RouterLink et RouterOutlet**

![Navigation avec RouterLink et RouterOutlet](img_70.png)

**Création du composant Customers**

![Création du composant Customers](img_85.png)

**Ajout de la route des clients**

![Ajout de la route des clients](img_86.png)

**Création du composant BotUi**

![Création du composant BotUi](img_93.png)

**Route du chatbot**

![Route du chatbot](img_94.png)

### 3.2 Consultation des comptes et des clients

Angular envoie ses requêtes au port `9999` depuis le port `4200`. La [configuration CORS](gateway-service/src/main/resources/application.yml) de la Gateway autorise ces appels pendant le développement.

Les deux composants suivent le même principe. `HttpClient` récupère les données, `map` construit l’état de succès et `catchError` prépare un message en cas d’échec. Dans la vue, `AsyncPipe` lit cet état et `@for` affiche une ligne par résultat.

![Liste des six comptes au démarrage, avec solde, date, type et numéro du client](img_75.png)

#### Comptes · De la requête au tableau · 6 captures

**Règles CORS de la Gateway**

![Règles CORS de la Gateway](img_71.png)

**Modèle Account et états de la requête**

![Modèle Account et états de la requête](img_72.png)

**Récupération des comptes avec HttpClient**

![Récupération des comptes avec HttpClient](img_73.png)

**Affichage avec AsyncPipe**

![Affichage avec AsyncPipe](img_74.png)

**Traitement des erreurs de consultation**

![Traitement des erreurs de consultation](img_76.png)

**Résultat du test en cas d’échec**

![Résultat du test en cas d’échec](img_77.png)

#### Clients · Modèle, tableau et tests · 6 captures

**Modèle Customer et état de la liste**

![Modèle Customer et état de la liste](img_87.png)

**Appel HTTP du service client**

![Appel HTTP du service client](img_88.png)

**Affichage des clients avec AsyncPipe**

![Affichage des clients avec AsyncPipe](img_89.png)

**Tableau des trois clients**

![Tableau des trois clients](img_90.png)

**Chargement simulé en 3G**

![Chargement simulé en 3G](img_91.png)

**Message affiché pour une route introuvable**

![Message affiché pour une route introuvable](img_92.png)

### 3.3 Suivi du chargement

Le [service de chargement](angular-front/src/app/services/loading.ts) expose le signal `isLoading`. L’[intercepteur HTTP](angular-front/src/app/interceptors/loading-interceptor-interceptor.ts) active le signal au départ de la requête. L’opérateur RxJS `finalize` le désactive à la fin. Une simulation de réseau 3G permet de voir l’indicateur avant l’apparition du tableau.

#### Chargement · Signal, intercepteur et test · 7 captures

**Création du service de chargement**

![Création du service de chargement](img_78.png)

**Signal de lecture isLoading**

![Signal de lecture isLoading](img_79.png)

**Création de l’intercepteur**

![Création de l’intercepteur](img_80.png)

**Activation du signal et appel à finalize**

![Activation du signal et appel à finalize](img_81.png)

**Indicateur Bootstrap dans la page des comptes**

![Indicateur Bootstrap dans la page des comptes](img_82.png)

**Enregistrement dans app.config.ts**

![Enregistrement dans app.config.ts](img_83.png)

**Test du chargement dans le navigateur**

![Test du chargement dans le navigateur](img_84.png)

### 3.4 Du texte brut au tableau Markdown

Le formulaire lie le champ de saisie à `query` avec `ngModel`. Le serveur répond en texte brut. Le composant `ngx-markdown` interprète ensuite les en-têtes et les colonnes de la réponse pour afficher un tableau.

| Liste des comptes | Liste des clients |
| --- | --- |
| ![Six comptes renvoyés par le chatbot](img_98.png) | ![Trois clients et leurs adresses e-mail](img_101.png) |

#### Chatbot · Formulaire, requête et rendu Markdown · 5 captures

**Saisie de la question et affichage de la réponse**

![Saisie de la question et affichage de la réponse](img_96.png)

**Appel du chatbot via la Gateway**

![Appel du chatbot via la Gateway](img_97.png)

**Configuration de ngx-markdown**

![Configuration de ngx-markdown](img_99.png)

**Rendu de la réponse avec le composant Markdown**

![Rendu de la réponse avec le composant Markdown](img_100.png)

**Liste des clients après une demande d’ajout**

![Liste des clients après une demande d’ajout](img_103.png)

#### Chatbot · Indicateur de chargement · 3 captures

**Indicateur visible pendant la demande de la liste des clients**

![Indicateur visible pendant la demande de la liste des clients](img_104.png)

**Injection de LoadingService dans BotUi**

![Injection de LoadingService dans BotUi](img_105.png)

**Condition d’affichage de l’indicateur**

![Condition d’affichage de l’indicateur](img_106.png)

### 3.5 Affichage progressif de la réponse

| Requête via la Gateway | Comportement |
| --- | --- |
| `GET /EBANK-BOT/chat?query=Bonjour` | Le contrôleur renvoie la réponse complète avec `call().content()`. |
| `GET /EBANK-BOT/chatStream?query=Bonjour` | Le contrôleur renvoie un `Flux<String>` avec `stream().content()`. |

Le bouton de [BotUi](angular-front/src/app/bot-ui/bot-ui.ts) appelle `askAgentStream()`. À chaque événement `DownloadProgress`, Angular affiche le texte déjà reçu dans `partialText`. À la fin, le corps complet de la réponse remplace le texte provisoire.

![La première ligne du tableau est visible pendant que le bot génère la suivante](img_112.png)

*Test du streaming — La première ligne apparaît alors que l’indicateur de chargement est encore visible.*

#### Streaming · Du contrôleur Java au navigateur · 4 captures

**Production du flux dans le backend**

![Production du flux dans le backend](img_107.png)

**Exposition du flux HTTP**

![Exposition du flux HTTP](img_108.png)

**Lecture des événements HTTP et du texte partiel**

![Lecture des événements HTTP et du texte partiel](img_110.png)

**Affichage progressif en Markdown**

![Affichage progressif en Markdown](img_111.png)

---

<a id="demo"></a>

## Démonstration guidée

| Étape | Action | Point à vérifier |
| ---: | --- | --- |
| 1 | Ouvrir [Eureka](http://localhost:8761) | Les services lancés sont enregistrés avec le statut `UP`. |
| 2 | Ouvrir [Customers](http://localhost:4200/customers) | Sur une base neuve, les clients portent les identifiants 1, 2 et 3. |
| 3 | Ouvrir [Accounts](http://localhost:4200/accounts) | Deux lignes portent le numéro de client 1. Relever leurs soldes. |
| 4 | Dans [Bot](http://localhost:4200/bot), demander « Quels sont les comptes du client 1 ? » | Comparer les deux comptes et leurs soldes avec la page précédente. |
| 5 | Demander « Donne-moi une recette de crêpes » | Vérifier la réponse prévue pour une question hors contexte. |

#### Diagnostic rapide si la démonstration bloque

| Symptôme | Vérification |
| --- | --- |
| La Gateway ne trouve aucun client | Comparer [l’accès direct](http://localhost:8056/customers) et [l’accès via la Gateway](http://localhost:9999/CUSTOMER-SERVICE/customers). Vérifier ensuite l’inscription dans Eureka. |
| Le compte affiche « no name » | Vérifier que le service des clients est joignable. Cette valeur vient du client de secours. |
| Le bot ne démarre pas | Vérifier les deux variables de messagerie et la disponibilité des services MCP sur les ports 8056 et 8057. |
| La première réponse est lente | Exécuter `ollama ps` pendant la requête. Avec un modèle chargé sur le processeur, commencer par une question courte. |
| Les données ont changé après un redémarrage | Les bases H2 sont en mémoire. Relire les identifiants courants avant de répéter un test. |

[Retour à l’architecture ↑](#architecture)
