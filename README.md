# mvc-monolithic-security

Application Spring Boot MVC (Thymeleaf + Spring Security) pour un site d'ecole, avec persistance PostgreSQL.

## Modifications realisees

### 1) Liaison PostgreSQL
- Ajout de `spring-boot-starter-data-jpa` et du driver `postgresql` dans `pom.xml`.
- Configuration datasource dans `application.properties`:
  - `spring.datasource.url=jdbc:postgresql://localhost:5432/sys_sec`
  - `spring.datasource.username=${DB_USERNAME:postgres}`
  - `spring.datasource.password=${DB_PASSWORD:passer}`
  - `spring.jpa.hibernate.ddl-auto=update`

### 2) Persistance des messages Contact
- La classe `Contact` est devenue une entite JPA (`contact_messages`).
- Ajout de champs metier:
  - `status` (defaut `NEW`)
  - `createdAt` (date de creation automatique via `@PrePersist`)
- Ajout du repository `ContactRepository`.
- `ContactService` sauvegarde maintenant en base (`contactRepository.save(contact)`).

### 3) Authentification en base de donnees (admin/user)
- Suppression des utilisateurs in-memory.
- Ajout de l'entite `AppUser` (`app_users`) avec:
  - `username` (unique)
  - `password` (hashe)
  - `authority`
  - `enabled`
- Ajout de `AppUserRepository`.
- Ajout de `DatabaseUserDetailsService` pour charger les utilisateurs depuis PostgreSQL.
- Ajout de `UserDataInitializer` pour inserer automatiquement (si absents):
  - `admin / DemoSecu@12345`
  - `user / DemoSecu@12345`
  - Les mots de passe sont stockes encodes (PasswordEncoder).

### 4) Login web personnalise
- Configuration `formLogin` personnalisee dans `ProjectSecurityConfig`:
  - page: `/login`
  - username param: `userid`
  - password param: `secretPwd`
- `/dashboard` est protege (`authenticated()`).
- Handlers personnalises:
  - succes: redirection `/dashboard` + message de succes en session
  - echec: redirection `/login?error=true`
- Affichage des messages:
  - erreur dans `login.html`
  - succes dans `dashboard.html`

### 5) Ajustements techniques
- Quelques classes ont ete rendues plus robustes sans dependre de l'annotation processing Lombok pour eviter des erreurs de compilation dans certains IDE/environnements.
- Build verifie avec succes:
  - `mvnw -DskipTests compile`

## Fichiers principaux modifies/ajoutes

- `pom.xml`
- `src/main/resources/application.properties`
- `src/main/java/com/eazybytes/eazyschool/config/ProjectSecurityConfig.java`
- `src/main/java/com/eazybytes/eazyschool/model/Contact.java`
- `src/main/java/com/eazybytes/eazyschool/repository/ContactRepository.java`
- `src/main/java/com/eazybytes/eazyschool/service/ContactService.java`
- `src/main/java/com/eazybytes/eazyschool/model/AppUser.java`
- `src/main/java/com/eazybytes/eazyschool/repository/AppUserRepository.java`
- `src/main/java/com/eazybytes/eazyschool/security/DatabaseUserDetailsService.java`
- `src/main/java/com/eazybytes/eazyschool/bootstrap/UserDataInitializer.java`
- `src/main/java/com/eazybytes/eazyschool/controller/LoginController.java`
- `src/main/java/com/eazybytes/eazyschool/controller/DashboardController.java`
- `src/main/java/com/eazybytes/eazyschool/handler/CustomAuthenticationSuccessHandler.java`
- `src/main/java/com/eazybytes/eazyschool/handler/CustomAuthenticationFailureHandler.java`
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/dashboard.html`

## Prerequis

- Java 21+ (projet configure pour compiler en 21)
- Maven (ou `mvnw`)
- PostgreSQL local

## Demarrage rapide

1. Creer la base:

```sql
CREATE DATABASE sys_sec;
```

2. Verifier/modifier si besoin les credentials:
- dans les variables d'environnement:
  - `DB_USERNAME`
  - `DB_PASSWORD`
- ou laisser les valeurs par defaut (`postgres` / `passer`).

3. Lancer l'application:

```bash
mvnw spring-boot:run
```

4. Ouvrir:
- `http://localhost:8082/login`

## Comptes de test

- `admin` / `DemoSecu@12345`
- `user` / `DemoSecu@12345`

Note: ces comptes sont crees automatiquement au demarrage seulement s'ils n'existent pas deja dans `app_users`.

## Tables attendues

### `app_users`
- `user_id` (PK)
- `username` (unique)
- `password` (encode)
- `authority`
- `enabled`

### `contact_messages`
- `contact_id` (PK)
- `name`
- `mobile_num`
- `email`
- `subject`
- `message`
- `status`
- `created_at`

## Verification fonctionnelle

1. Connexion:
- aller sur `/login`
- tester `admin` puis `user`
- verifier le message "Connexion reussie..." sur `/dashboard`

2. Formulaire Contact:
- remplir `/contact`
- soumettre
- verifier l'insertion en base dans `contact_messages`

## Remarques

- `spring.jpa.hibernate.ddl-auto=update` met a jour le schema automatiquement.
- `CSRF` est actuellement desactive dans la config securite. Pour la production, il est recommande de le reactiver.
