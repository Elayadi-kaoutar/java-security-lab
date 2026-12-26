# Java Security Lab

> A pure Java desktop cybersecurity lab: cryptography, TLS, authentication and vulnerability protection.

![Java](https://img.shields.io/badge/Java-21-orange) ![Swing](https://img.shields.io/badge/UI-Swing-8B5CF6) ![Maven](https://img.shields.io/badge/Build-Maven-blue) ![SQLite](https://img.shields.io/badge/DB-SQLite-22C55E)

A university project that puts our "Security in Java" presentation into practice. The application interface is in French.

> ⚠️ **For educational use only.** The project contains deliberately vulnerable code
> (SQL injection demo). Do not reuse it in production.

## Features

| Category | Content |
|---|---|
| 🔐 Cryptography & TLS | AES-256-GCM, RSA-OAEP, SHA-256, TLS 1.3 server and client, X.509 certificates |
| 👤 Authentication & Authorization | BCrypt, JWT HS256, ADMIN / USER roles, OAuth2 + PKCE (simulation) |
| 🛡️ Vulnerability Protection | SQL injection, XSS (simulation), CSRF (simulation), best practices |

## Quick start

```bash
git clone https://github.com/VOTRE_UTILISATEUR/java-security-lab.git
cd java-security-lab
mvn clean package
java -jar target/java-security-lab-1.0.0.jar
```

Requirements: JDK 21 and Maven 3.8+.

## Screenshots

| Trusted certificate | Rejected certificate |
|---|---|
| ![Trusted TLS](docs/images/tls-approuve.png) | ![Rejected TLS](docs/images/tls-refuse.png) |
| **JWT** | **Access Denied** |
| ![JWT](docs/images/jwt.png) | ![Access Denied](docs/images/access-denied.png) |
| **SQL Injection** | **XSS** |
| ![SQL Injection](docs/images/sql-injection.png) | ![XSS](docs/images/xss.png) |

---

## 1. Overview
A Java Swing desktop application with three categories: Cryptography & TLS,
Authentication & Authorization, and Vulnerability Protection.

## 2. Learning objectives
Practise encryption, hashing and TLS; tell authentication apart from authorization;
observe local attacks (SQL injection, XSS, CSRF) and their countermeasures.

## 3. Technologies
Java 21, Swing, JCA/JCE, JSSE, keytool and PKCS12, jBCrypt, JDBC + SQLite, Maven, JUnit 5.
No web framework, no web server.

## 4. Global architecture
Layered architecture with MVC for Swing. Each view implements a `View` interface declared by
its controller, so the controller never depends on the concrete Swing class.
Dependencies are wired in `app/ApplicationContext`.

## 5. Layers
| Layer | Package | Responsibility |
|---|---|---|
| Presentation | `ui` | Display and input, no business rules |
| Controller | `controller` | Events, `SwingWorker`, messages |
| Service | `service` | Business rules and role checks |
| Security | `security` | AES, RSA, SHA-256, BCrypt, JWT, TLS, CSRF, encoding |
| Data access | `repository` | JDBC |
| Model | `model` | Records, enums, business exception |

## 6. Project structure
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

## 7. The three parts
**Cryptography & TLS.** AES-256-GCM (random IV, tampering detected), RSA 2048 OAEP,
comparison table, SHA-256 (comparison, avalanche effect), real TLS 1.3 server and client.
Internal handshake messages are labelled as theory because JSSE does not expose them.

**Authentication & Authorization.** Registration, login, BCrypt (cost 12), 15-minute HS256 JWT,
ADMIN/USER roles. The first account created is ADMIN. The role is reloaded from the database for
each protected action. OAuth2 (Authorization Code + PKCE) is **simulated in memory**; there is no
connection to a real provider. Logging out discards the local token but does not revoke it.

**Vulnerability Protection.** Real SQL injection against a fictitious in-memory database. XSS and
CSRF are **simulations**, since there is no browser. The XSS encoding applies to HTML content only.

## 8. Architecture diagram
```mermaid
flowchart TD
  UI[ui : Swing] --> C[controller]
  C --> S[service]
  S --> SEC[security : JCA, JSSE, JWT]
  S --> R[repository : JDBC]
  R --> DB[(SQLite)]
  SEC --> KS[(PKCS12 keystores)]
```

## 9. Sequence diagrams
### Login and protected access
```mermaid
sequenceDiagram
  actor U as User
  participant V as LoginPanel
  participant C as LoginController
  participant S as AuthenticationService
  participant R as UserRepository
  U->>V: credentials
  V->>C: onLogin
  C->>S: login (SwingWorker)
  S->>R: findByUsername
  R-->>S: BCrypt hash and role
  S->>S: verify password, sign JWT
  S-->>C: token
  C-->>V: showToken
  U->>V: ADMIN action (Authorization tab)
  Note over S: AuthorizationService checks the JWT, then the role
```
### TLS connection
```mermaid
sequenceDiagram
  participant C as TlsClient
  participant S as TlsServer
  C->>S: ClientHello
  S->>C: ServerHello, Certificate, CertificateVerify, Finished
  C->>C: validation (truststore and hostname)
  alt trusted certificate
    C->>S: Finished, then encrypted data
    S-->>C: encrypted reply
  else unknown certificate
    C->>S: certificate_unknown alert
  end
```

## 10. Installation and execution
Requirements: JDK 21 and Maven 3.8+ (Internet access on the first build to download dependencies).
```
mvn clean package
java -jar target/java-security-lab-1.0.0.jar
```
Run it from the project root: data is stored in `data/`
(another folder: `java -Dlab.data=path -jar ...`).

## 11. Certificates
The button "1. Générer les certificats" runs keytool and creates, in `data/tls`:
`server-keystore.p12` (private key), `client-truststore.p12` (trusted certificate) and
`untrusted-truststore.p12` (a different certificate, to trigger the rejection).

Password: the `LAB_KEYSTORE_PASSWORD` variable (6 characters minimum). Without it, a random
password is created at each launch, so certificates must be generated again.
Manual generation: `scripts/generate-certs.sh` or `.bat`, with the same variable.

## 12. Database
Nothing to install. `data/lab.db` is created at startup with the table
`users(id, username, password_hash, role)`. Delete `data/` to start over.
The SQL injection demo uses a separate in-memory database.

## 13. Usage examples
| Scenario | Actions | Expected result |
|---|---|---|
| AES | Generate, encrypt, change one character, decrypt | Rejected |
| Roles | Create `chef` then `alice`; log in as alice; list accounts | Access Denied |
| JWT | Log in, click "Falsifier le rôle" | INVALID_SIGNATURE |
| TLS | Buttons 1, 2, then 3 | Success, then PKIX error |
| SQL | `admin' --` with both buttons | Accepted, then rejected |
| CSRF | Both attacks | Transfer accepted, then rejected |

## 14. Security tests
`mvn test` runs 12 tests: AES integrity, RSA limit, SHA-256 test vector, BCrypt, JWT (valid,
expired, wrong key, malformed), CSRF token, HTML encoding, role checks, TLS accepted and rejected,
PKCE, SQL injection before and after protection.

## Limitations (a lab, not a product)
No login rate limiting and no JWT revocation. The JWT key changes at each launch.
AES and RSA keys are displayed for demonstration purposes only.