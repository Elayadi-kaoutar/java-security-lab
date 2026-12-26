# Java Security Lab

## 1. Présentation
Application Desktop Java Swing qui accompagne l'exposé « Sécurité en Java ».
Trois catégories : Cryptography & TLS, Authentication & Authorization, Vulnerability Protection.

## 2. Objectifs pédagogiques
Manipuler le chiffrement, le hachage et TLS ; distinguer authentification et autorisation ;
observer des attaques locales (injection SQL, XSS, CSRF) et leurs parades.

## 3. Technologies
Java 21, Swing, JCA/JCE, JSSE, keytool et PKCS12, jBCrypt, JDBC + SQLite, Maven, JUnit 5.
Aucun framework Web, aucun serveur Web.

## 4. Architecture globale
Architecture en couches avec MVC pour Swing. Chaque vue implémente une interface `View`
déclarée par son contrôleur : le contrôleur ne connaît donc pas la classe Swing concrète.
Les dépendances sont assemblées dans `app/ApplicationContext`.

## 5. Les couches
| Couche | Package | Responsabilité |
|---|---|---|
| Présentation | `ui` | Affichage et saisie, aucune règle métier |
| Contrôleur | `controller` | Événements, `SwingWorker`, messages |
| Service | `service` | Règles métier et contrôle des rôles |
| Sécurité | `security` | AES, RSA, SHA-256, BCrypt, JWT, TLS, CSRF, encodage |
| Données | `repository` | JDBC |
| Modèle | `model` | Records, enums, exception métier |

## 6. Arborescence
```
pom.xml
scripts/  generate-certs.sh, generate-certs.bat
src/main/java/com/javasecuritylab/
  app/  AppConfig, ApplicationContext, Main
  controller/  BackgroundTask, StatusView
  controller/auth/  AccessController, JwtController, LoginController, OAuthController
  controller/crypto/  AesController, HashingController, RsaController, TlsController
  controller/vulnerability/  CsrfController, SqlInjectionController, XssController
  model/  CertificateInfo, HandshakeStep, JwtValidation, LoginAttempt, OperationResult, Permission, Role, SecurityLabException, TlsResult, User
  repository/  Database, JdbcUserRepository, SqlInjectionDemoRepository, UserRepository
  security/crypto/  AesGcmCipher, RsaCipher, Sha256Hasher
  security/csrf/  CsrfTokenManager
  security/jwt/  HmacJwtProvider, JsonCodec, JwtProvider
  security/oauth/  SimulatedAuthorizationServer
  security/password/  BcryptPasswordHasher, PasswordHasher
  security/tls/  KeytoolRunner, ObservingTrustManager, SslContextFactory, TlsClient, TlsServer
  security/web/  InputValidator, OutputEncoder
  service/auth/  AccessDeniedException, AuthenticationService, AuthorizationService, SessionContext
  service/crypto/  EncryptionService, HashingService
  service/oauth/  OAuth2SimulationService
  service/tls/  CertificateService, TlsDemoService
  service/vulnerability/  CsrfService, SqlInjectionService, XssService
  ui/  MainFrame, Sidebar
  ui/auth/  AuthorizationPanel, LoginPanel, OAuthPanel
  ui/component/  DarkTabs, LabPanel, ResultTable, StatusBanner, StyledButton
  ui/crypto/  AesPanel, ComparisonPanel, HashingPanel, RsaPanel, TlsPanel
  ui/theme/  DarkTheme
  ui/vulnerability/  BestPracticesPanel, CsrfPanel, SqlInjectionPanel, XssPanel
src/test/java/com/javasecuritylab/
  repository/  SqlInjectionTest
  security/  CryptoAndTokenTest
  service/  ServicesTest
```

## 7. Les trois parties
**Cryptography & TLS.** AES-256-GCM (IV aléatoire, altération détectée), RSA 2048 OAEP,
tableau comparatif, SHA-256 (comparaison, effet avalanche), serveur et client TLS 1.3 réels.
Les messages internes du handshake sont marqués « Théorie », car JSSE ne les expose pas.

**Authentication & Authorization.** Inscription, connexion, BCrypt (coût 12), JWT HS256
de 15 minutes, rôles ADMIN/USER. Le premier compte créé est ADMIN. Le rôle est relu en base à
chaque action. OAuth2 (Authorization Code + PKCE) est **simulé en mémoire** ; aucune connexion à un
fournisseur réel n'est implémentée. La déconnexion oublie le jeton local mais ne le révoque pas.

**Vulnerability Protection.** Injection SQL réelle sur une base fictive en mémoire. XSS et CSRF sont
des **simulations**, faute de navigateur. L'encodage XSS vaut pour le contenu HTML uniquement.

## 8. Diagramme d'architecture
```mermaid
flowchart TD
  UI[ui : Swing] --> C[controller]
  C --> S[service]
  S --> SEC[security : JCA, JSSE, JWT]
  S --> R[repository : JDBC]
  R --> DB[(SQLite)]
  SEC --> KS[(Keystores PKCS12)]
```

## 9. Diagrammes de séquence
### Connexion et accès protégé
```mermaid
sequenceDiagram
  actor U as Utilisateur
  participant V as LoginPanel
  participant C as LoginController
  participant S as AuthenticationService
  participant R as UserRepository
  U->>V: identifiants
  V->>C: onLogin
  C->>S: login (SwingWorker)
  S->>R: findByUsername
  R-->>S: empreinte BCrypt et rôle
  S->>S: vérification puis signature du JWT
  S-->>C: token
  C-->>V: showToken
  U->>V: action ADMIN (onglet Autorisation)
  Note over S: AuthorizationService vérifie le JWT puis le rôle
```
### Connexion TLS
```mermaid
sequenceDiagram
  participant C as TlsClient
  participant S as TlsServer
  C->>S: ClientHello
  S->>C: ServerHello, Certificate, CertificateVerify, Finished
  C->>C: validation (truststore et nom d'hôte)
  alt certificat approuvé
    C->>S: Finished puis données chiffrées
    S-->>C: réponse chiffrée
  else certificat inconnu
    C->>S: alerte certificate_unknown
  end
```

## 10. Installation et exécution
Prérequis : JDK 21 et Maven 3.8+ (Internet au premier build pour les dépendances).
```
mvn clean package
java -jar target/java-security-lab-1.0.0.jar
```
Lancez la commande depuis la racine du projet : les données vont dans `data/`
(autre dossier : `java -Dlab.data=chemin -jar ...`).

## 11. Certificats
Le bouton « 1. Générer les certificats » appelle keytool et crée dans `data/tls` :
`server-keystore.p12` (clé privée), `client-truststore.p12` (certificat approuvé) et
`untrusted-truststore.p12` (un autre certificat, pour provoquer le refus).

Mot de passe : variable `LAB_KEYSTORE_PASSWORD` (6 caractères minimum). Sans elle, un mot de passe
aléatoire est créé à chaque lancement : il faut alors regénérer les certificats.
Génération manuelle : `scripts/generate-certs.sh` ou `.bat`, avec la même variable.

## 12. Base de données
Aucune installation. `data/lab.db` est créée au démarrage avec la table
`users(id, username, password_hash, role)`. Supprimez `data/` pour repartir de zéro.
La base de la démonstration SQL est en mémoire et séparée.

## 13. Exemples d'utilisation
| Scénario | Actions | Résultat attendu |
|---|---|---|
| AES | Générer, chiffrer, modifier un caractère, déchiffrer | Rejet |
| Rôles | Créer `chef` puis `alice` ; se connecter en alice ; lister les comptes | Access Denied |
| JWT | Se connecter, « Falsifier le rôle » | INVALID_SIGNATURE |
| TLS | Boutons 1, 2 puis 3 | Succès puis erreur PKIX |
| SQL | `admin' --` sur les deux boutons | Accepté puis refusé |
| CSRF | Les deux attaques | Virement accepté puis refusé |

## 14. Tests de sécurité
`mvn test` lance 12 tests : intégrité AES, limite RSA, vecteur SHA-256, BCrypt, JWT (valide, expiré,
mauvaise clé, mal formé), jeton CSRF, encodage HTML, contrôle des rôles, TLS accepté et refusé,
PKCE, injection SQL avant et après protection.

## Limites (laboratoire, pas un produit)
Pas de limitation des tentatives de connexion ni de révocation des JWT. La clé JWT change à chaque
lancement. Les clés AES et RSA sont affichées pour la démonstration uniquement.
