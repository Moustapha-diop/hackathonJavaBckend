# Backend - Plateforme de gestion de Hackathon (Spring Core MVC)

Ce backend respecte **exactement** l'architecture Spring Core MVC utilisee dans
`CourSprintCoreMvc.zip` :

- Pas de Spring Boot : Maven `packaging=war`, pas de `spring-boot-starter-*`.
- Aucune classe `Application.java` avec `@SpringBootApplication`.
- Configuration 100% Java (pas de `web.xml`) :
  - `AppInitializer` (implements `WebApplicationInitializer`) remplace `web.xml` et enregistre le `DispatcherServlet`.
  - `AppConfig` (`@Configuration @ComponentScan @EnableJpaRepositories @PropertySource @EnableWebMvc`) declare a la main le `DataSource`, l'`EntityManagerFactory` et le `PlatformTransactionManager`, exactement comme dans le TP.
  - `application.properties` pour la config DB (`db.driver`, `db.url`, `db.username`, `db.password`, `hibernate.*`).
- Meme organisation de packages que le TP : `entities`, `Repository` (majuscule), `Service` (majuscule), `controller` (minuscule), `config`.
- Entites Lombok (`@Data @AllArgsConstructor @NoArgsConstructor @Entity`), Repository = interfaces `JpaRepository`, Service = classes `@Service` avec injection par constructeur/`@Autowired`, Controller = `@RestController` + `@RequestMapping`.

La seule couche ajoutee par rapport au TP est la **securite JWT** (`config/SecurityConfig.java`,
`security/*`), car le cahier des charges l'exige, mais elle est ecrite "a la main" (pas de Spring Boot Security starter) : `SecurityFilterChain` déclaré en bean, filtre JWT `OncePerRequestFilter`, et `AbstractSecurityWebApplicationInitializer` pour brancher le filtre dans le conteneur servlet (Tomcat).

## Prerequis

- JDK 17
- Maven 3.9+
- MySQL 8 (le schema `hackathon_db` est cree automatiquement grace a `createDatabaseIfNotExist=true`)
- Tomcat 10+ (Jakarta EE 10 / `jakarta.servlet` 6.0) ou tout conteneur compatible Servlet 6.0

## Configuration base de donnees

Fichier `src/main/resources/application.properties` :

```
db.url=jdbc:mysql://localhost:3306/hackathon_db?useSSL=false&serverTimezone=UTC&createDatabaseIfNotExist=true
db.username=root
db.password=
```

Adaptez `db.username` / `db.password` a votre installation MySQL.

## Lancement

```bash
mvn clean package
# puis deployer le .war genere (target/hackathon-platform-backend.war) sur Tomcat
```

Au premier demarrage, un compte administrateur est cree automatiquement (`DataInitializer`) :

- **username** : `admin`
- **password** : `Admin@123`
- **role** : `ROLE_ADMIN`

(A changer immediatement en environnement reel.)

## Authentification JWT

1. `POST /api/auth/register` -> cree un compte (`ROLE_PARTICIPANT` par defaut).
2. `POST /api/auth/login` -> renvoie un token JWT (`Authorization: Bearer <token>` a utiliser sur toutes les routes protegees).

Le token contient : `sub` (username), `role`, `userId`, et expire au bout de 24h (`jwt.expiration.ms`).

## Roles

| Role              | Droits |
|-------------------|--------|
| `ROLE_PARTICIPANT`| Creer/rejoindre/quitter une equipe, soumettre/modifier le projet de sa propre equipe |
| `ROLE_JURY`       | Consulter tous les projets, noter (Innovation / Technique / Presentation) |
| `ROLE_ADMIN`      | Gestion globale : utilisateurs, equipes, projets, publication des resultats |

## Endpoints principaux

### Auth
- `POST /api/auth/register`
- `POST /api/auth/login`

### Equipes (authentifie)
- `POST /api/teams` - creer une equipe (l'utilisateur devient automatiquement membre)
- `GET /api/teams` - lister toutes les equipes
- `GET /api/teams/{id}` - detail d'une equipe
- `GET /api/teams/{id}/members` - membres d'une equipe
- `POST /api/teams/{id}/join` - rejoindre une equipe (un participant ne peut etre que dans une seule equipe a la fois)
- `POST /api/teams/{id}/leave` - quitter une equipe
- `GET /api/teams/me` - mon equipe

### Projets (authentifie)
- `POST /api/projects?teamId={id}` - soumettre le projet de son equipe (une seule soumission par equipe)
- `GET /api/projects` - lister les projets
- `GET /api/projects/{id}` - detail d'un projet
- `PUT /api/projects/{id}` - modifier son projet (reserve aux membres de l'equipe, bloque si deadline configuree et depassee)

### Jury (`ROLE_JURY` ou `ROLE_ADMIN`)
- `GET /api/jury/projects` - consulter tous les projets a evaluer
- `POST /api/jury/evaluations` - noter un projet (`innovationScore`, `technicalScore`, `presentationScore`, `comment`, `projectId`)
- `GET /api/jury/projects/{id}/evaluations` - voir les evaluations d'un projet

### Classement (authentifie)
- `GET /api/leaderboard` - classement trie par score moyen decroissant.
  Visible par tous une fois **publie** par l'admin ; visible en avance par `ADMIN`/`JURY`.

### Admin (`ROLE_ADMIN`)
- `GET /api/admin/users` / `DELETE /api/admin/users/{id}` / `PUT /api/admin/users/{id}/role`
- `DELETE /api/admin/teams/{id}`
- `GET /api/admin/projects` / `DELETE /api/admin/projects/{id}`
- `POST /api/admin/results/publish` / `POST /api/admin/results/unpublish` / `GET /api/admin/results/status`

## Bonus implementes

- **Deadline de soumission** (optionnelle) : ajoutez `hackathon.submission.deadline=2026-08-20T23:59:00` dans `application.properties` pour bloquer toute soumission/modification de projet apres cette date. Laissez la cle absente ou vide pour desactiver la contrainte.
- **Publication des resultats** : le classement reste prive (visible seulement par ADMIN/JURY) tant que l'admin n'a pas appele `POST /api/admin/results/publish`.

## Choix d'implementation a connaitre (a valider avec vous)

- Un **participant ne peut appartenir qu'a une seule equipe a la fois** (contrainte metier raisonnable non explicitement contradictoire avec le cahier des charges).
- Une **equipe ne peut soumettre qu'un seul projet** (`OneToOne Team <-> Project`), modifiable ensuite via `PUT`.
- Un **jury peut modifier sa note** tant qu'il ne soumet qu'une seule evaluation par projet (upsert sur `POST /api/jury/evaluations`).
- Les criteres de notation (**Innovation / Technique / Presentation**) sont notes sur 20 chacun ; le score global est leur moyenne.

## Documentation API (Swagger / OpenAPI)

Une fois l'application deployee, la documentation interactive est disponible sur :

- **Swagger UI** : `http://localhost:8080/hackathon-platform-backend/swagger-ui.html`
- **Spec JSON** : `http://localhost:8080/hackathon-platform-backend/api-docs`

⚠️ Spring Core MVC ne fournit pas d'auto-configuration Swagger comme Spring Boot.
L'integration est faite "a la main" dans `config/OpenApiConfig.java` en import direct
des classes internes de springdoc-openapi (voir commentaire dans le fichier et
[ce ticket officiel](https://github.com/springdoc/springdoc-openapi/issues/2343) qui
documente cette methode). Si springdoc publie une nouvelle version majeure avec des
packages internes renommes, il faudra ajuster les imports dans `OpenApiConfig.java`
en consequence (`org.springdoc.core.configuration.*`, `org.springdoc.webmvc.core.configuration.*`).

Pour tester un endpoint protege depuis Swagger UI :
1. Executez `POST /api/auth/login`, recuperez le `token` dans la reponse
2. Cliquez sur le bouton **Authorize** (cadenas) en haut de la page Swagger
3. Collez le token (sans le prefixe `Bearer`) et validez

## Rapport PDF

Le rapport de projet complet (contexte, architecture, choix techniques, captures des
endpoints, etc.) est fourni separement : `Rapport-Hackathon-Platform.pdf`.


