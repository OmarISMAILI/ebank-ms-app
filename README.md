# ebank-ms-app
## Partie 1
### &emsp;1) Développement du microservice Customer-Service
#### &emsp;&emsp;&emsp;1.1) Class Customer
![img.png](img.png)
#### &emsp;&emsp;&emsp;1.2) Customer Repository
![img_1.png](img_1.png)
#### &emsp;&emsp;&emsp;1.3) Customer Service
![img_2.png](img_2.png)
#### &emsp;&emsp;&emsp;1.4) Customer Rest Controller
![img_3.png](img_3.png)
#### &emsp;&emsp;&emsp;1.5) Configuration Application Propreties
![img_11.png](img_11.png)
#### &emsp;&emsp;&emsp;1.6) Le test
![img_4.png](img_4.png)

### &emsp;2) Développement du microservice Ebank-Service
#### &emsp;&emsp;&emsp;2.1) Class BankAccount

![img_5.png](img_5.png)
#### &emsp;&emsp;&emsp;2.2) BankAccountRepository
![img_6.png](img_6.png)
#### &emsp;&emsp;&emsp;2.3) EbankService
![img_7.png](img_7.png)
#### &emsp;&emsp;&emsp;2.4) EbankRestController
![img_8.png](img_8.png)
#### &emsp;&emsp;&emsp;2.5) Configuration Application Propreties
![img_12.png](img_12.png)
#### &emsp;&emsp;&emsp;2.6) Le test
![img_9.png](img_9.png)
par ID
![img_10.png](img_10.png)

### &emsp;3) Développement du microservice Gateway-Service
#### &emsp;&emsp;&emsp;3.1 Routage statique
![img_13.png](img_13.png)
#### &emsp;&emsp;&emsp;3.2 Configuration application.propreties
![img_14.png](img_14.png)
#### &emsp;&emsp;&emsp;2.1 Test du routage statique

Ebank-Service
![img_15.png](img_15.png)

Customer-Service
![img_16.png](img_16.png)
### &emsp;4) Développement du microservice Discovery-Service
#### &emsp;&emsp;&emsp;4.1 activation du serveur
![img_17.png](img_17.png)
#### &emsp;&emsp;&emsp;4.1 Configuration Application Propreties
![img_18.png](img_18.png)
#### &emsp;&emsp;&emsp;4.2 le test
![img_19.png](img_19.png)
### &emsp;5) OpenFeign
#### &emsp;&emsp;&emsp;5.1 CustomerRestClient
![img_20.png](img_20.png)
#### &emsp;&emsp;&emsp;5.2 Configuration du système de routage de manière dynamique
![img_21.png](img_21.png)
#### &emsp;&emsp;&emsp;5.3 Test du routage dynamique

Ebank-Service
![img_22.png](img_22.png)

Customer-Service
![img_23.png](img_23.png)
#### &emsp;&emsp;&emsp;5.4 Communication synchrone de Ebank-Service vers Customer-Service avec OpenFeign
![img_24.png](img_24.png)
#### &emsp;&emsp;&emsp;5.5 Test de communication
![img_25.png](img_25.png)
### &emsp;6) Resillience4J Circuit Breaker
#### &emsp;&emsp;&emsp;6.1 Tolérance aux pannes avec @CircuitBreaker et client par défaut
![img_26.png](img_26.png)
#### &emsp;&emsp;&emsp;6.2 Test du client par défaut
![img_27.png](img_27.png)

## Partie 2
### &emsp;1) Développement de l'agent IA basé sur Spring AI
#### &emsp;&emsp;&emsp;1.1 Configuration d'application.properties (clé OpenAI, modèle gpt-4o et Ollama qwen3:4b-instruct)
![img_29.png](img_29.png)
#### &emsp;&emsp;&emsp;1.2 EbankChatBotController
![img_30.png](img_30.png)
#### &emsp;&emsp;&emsp;1.3 Gestion de la mémoire conversationnelle de l'agent IA (ChatMemory)
![img_31.png](img_31.png)
#### &emsp;&emsp;&emsp;1.4 Test de la mémoire 
![img_32.png](img_32.png)

### &emsp;2) MCP
#### &emsp;&emsp;&emsp;2.1 Rendre customer-service accessible via MCP
![img_33.png](img_33.png)
#### &emsp;&emsp;&emsp;2.2 EbankAIAgent comme client MCP 
![img_35.png](img_35.png)
#### &emsp;&emsp;&emsp;2.3 Test MCP 

getAllCustomers
![img_36.png](img_36.png)

saveCustomer
![img_39.png](img_39.png)

getAllCustomers après ajout
![img_40.png](img_40.png)

getCustomerById
![img_41.png](img_41.png)

#### &emsp;&emsp;&emsp;2.3 System prompt
![img_43.png](img_43.png)

Test avec un prompt hors contexte
![img_42.png](img_42.png)

Test avec un prompt dans le contexte
![img_45.png](img_45.png)
#### &emsp;&emsp;&emsp;2.4 Rendre ebank-service accessible via MCP
![img_47.png](img_47.png)

getAllBankAccounts
![img_48.png](img_48.png)

saveBankAccount
![img_49.png](img_49.png)

#### &emsp;&emsp;&emsp;2.5 Exposer le chatbot via la Gateway
![img_50.png](img_50.png)

### &emsp;3) Intégration de l'agent IA avec Discord
#### &emsp;&emsp;&emsp;3.1 Création de DiscordBot
![img_52.png](img_52.png)

Configuration du token dans application.properties
![img_53.png](img_53.png)
#### &emsp;&emsp;&emsp;3.2 Adaptation de la mémoire conversationnelle
Remplacer
HttpSession par un identifiant de conversation de type String.
![img_54.png](img_54.png)

#### &emsp;&emsp;&emsp;3.3 Test du bot Discord
![img_51.png](img_51.png)

### &emsp;4) Intégration de l'agent IA avec Telegram
#### &emsp;&emsp;&emsp;4.1 Création de TelegramBot
![img_57.png](img_57.png)
![img_58.png](img_58.png)
![img_59.png](img_59.png)
#### &emsp;&emsp;&emsp;4.2 Résolution du conflit entre Telegram et Eureka
Désactivation de Jersey dans le client Eureka afin de résoudre
le conflit de dépendances avec Telegram.
![img_56.png](img_56.png)
#### &emsp;&emsp;&emsp;4.3 Test du bot Telegram
![img_55.png](img_55.png)

## Partie 3
### &emsp;1) Création et configuration du projet Angular
#### &emsp;&emsp;&emsp;1.1 Création du projet Angular
`ng new angular-front`

`cd angular-front`

`npm install bootstrap bootstrap-icons`

`ng serve`

![img_61.png](img_61.png)
#### &emsp;&emsp;&emsp;1.2 Installation et configuration de Bootstrap et Bootstrap Icons
![img_62.png](img_62.png)
#### &emsp;&emsp;&emsp;1.3 Création de la barre de navigation (Navbar)
![img_63.png](img_63.png)
![img_65.png](img_65.png)
![img_64.png](img_64.png)

### &emsp;2) Création des composants et configuration du routage

#### &emsp;&emsp;&emsp;2.1 Création du composant Accounts
![img_68.png](img_68.png)

#### &emsp;&emsp;&emsp;2.2 Configuration des routes
![img_67.png](img_67.png)
#### &emsp;&emsp;&emsp;2.3 Configuration de la navigation avec RouterLink et RouterOutlet
![img_70.png](img_70.png)
### &emsp;3) Consultation des comptes bancaires
#### &emsp;&emsp;&emsp;3.1 Configuration du CORS au niveau de la Gateway
![img_71.png](img_71.png)
#### &emsp;&emsp;&emsp;3.2 Création du modèle Account et gestion des états de la requête
![img_72.png](img_72.png)
#### &emsp;&emsp;&emsp;3.3 Récupération des comptes bancaires avec HttpClient et gestion des erreurs avec RxJS
![img_73.png](img_73.png)
#### &emsp;&emsp;&emsp;3.4 Affichage des comptes bancaires avec AsyncPipe
![img_74.png](img_74.png)
#### &emsp;&emsp;&emsp;3.5 Test de l'affichage des comptes bancaires
![img_75.png](img_75.png)
#### &emsp;&emsp;&emsp;3.6 Gestion d'erreur
![img_76.png](img_76.png)
![img_77.png](img_77.png)
### &emsp;4) Loading Service
#### &emsp;&emsp;&emsp;4.1 Creation du LoadingService
![img_78.png](img_78.png)

#### &emsp;&emsp;&emsp;4.2 Gestion du chargement avec les Signals
![img_79.png](img_79.png)

#### &emsp;&emsp;&emsp;4.3 Création de l'intercepteur HTTP
![img_80.png](img_80.png)

#### &emsp;&emsp;&emsp;4.4 Implémentation de l'intercepteur HTTP
![img_81.png](img_81.png)

#### &emsp;&emsp;&emsp;4.4 Ajout du Spinner Bootstrap
![img_82.png](img_82.png)

#### &emsp;&emsp;&emsp;4.6 Enregistrement de l'intercepteur dans app.config.ts
![img_83.png](img_83.png)

#### &emsp;&emsp;&emsp;4.7 Test du chargement
![img_84.png](img_84.png)

### &emsp;5) Consultation des clients

#### &emsp;&emsp;&emsp;5.1 Création du composant Customers
![img_85.png](img_85.png)

#### &emsp;&emsp;&emsp;5.2 Configuration du routage et de la navigation
![img_86.png](img_86.png)

#### &emsp;&emsp;&emsp;5.3 Création du modèle Customer et gestion des états de la requête
![img_87.png](img_87.png)

#### &emsp;&emsp;&emsp;5.4 Récupération des clients avec HttpClient et gestion des erreurs avec RxJS
![img_88.png](img_88.png)

#### &emsp;&emsp;&emsp;5.5 Affichage des clients avec AsyncPipe
![img_89.png](img_89.png)

#### &emsp;&emsp;&emsp;5.6 Test de l'affichage des clients
![img_90.png](img_90.png)

#### &emsp;&emsp;&emsp;5.7 Test du chargement
![img_91.png](img_91.png)

#### &emsp;&emsp;&emsp;5.8 Test de la gestion des erreurs
![img_92.png](img_92.png)

### &emsp;6) Interface Chatbot
#### &emsp;&emsp;&emsp;6.1 Création du composant BotUi
![img_93.png](img_93.png)

#### &emsp;&emsp;&emsp;6.2 Configuration du routage et de la navigation
![img_94.png](img_94.png)

#### &emsp;&emsp;&emsp;6.3 Création de l'interface du chatbot
![img_96.png](img_96.png)

#### &emsp;&emsp;&emsp;6.4 Communication avec l'agent IA via la Gateway
![img_97.png](img_97.png)

#### &emsp;&emsp;&emsp;6.5 Installation et configuration de ngx-markdown
![img_99.png](img_99.png)

#### &emsp;&emsp;&emsp;6.6 Formatage des réponses avec ngx-markdown
![img_100.png](img_100.png)


#### &emsp;&emsp;&emsp;6.7 Test du chatbot
![img_98.png](img_98.png)
![img_101.png](img_101.png)
![img_102.png](img_102.png)
![img_103.png](img_103.png)

#### &emsp;&emsp;&emsp;6.8 Gestion du chargement avec Spinner
![img_104.png](img_104.png)

![img_105.png](img_105.png)

![img_106.png](img_106.png)


#### &emsp;&emsp;&emsp;6.9 Mise en place du streaming côté backend
![img_107.png](img_107.png)
![img_108.png](img_108.png)
#### &emsp;&emsp;&emsp;6.10 Intégration du streaming côté frontend
![img_110.png](img_110.png)
![img_111.png](img_111.png)
#### &emsp;&emsp;&emsp;6.11 Test du streaming
![img_112.png](img_112.png)