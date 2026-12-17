# Gestion de CV

Application web de gestion de CV réalisée dans le cadre du Master 2.
Elle permet de consulter un annuaire de personnes et leurs CV, de rechercher par nom, prénom ou titre d'activité,
et, après connexion, de modifier son profil, gérer ses activités et coopter une nouvelle personne.

## Technologies

- Java 21, Spring Boot 4.2 (Spring MVC, Spring Data JPA, Spring Security avec JWT)
- Base de données H2 en mémoire
- Swagger UI (springdoc-openapi)
- Vue.js 3 et Bootstrap 5 pour le frontend

## Prérequis

- Java 21
- Maven, pour la compilation (le wrapper `mvnw` fourni peut aussi être utilisé)

Le frontend est déjà compilé dans `src/main/resources/static/`.
Node.js n'est nécessaire ni pour lancer le JAR fourni ni pour reconstruire le projet Maven.

## Compilation et lancement

Les commandes Maven doivent être exécutées depuis le dossier contenant le fichier `pom.xml`.

Lancer le JAR fourni :

```sh
java -jar myapp.jar
```

Ou reconstruire le projet, puis lancer le nouveau JAR :

```sh
mvn clean package
java -jar target/myapp.jar
```

L'application est disponible sur http://localhost:8080.

## Comptes de démonstration

| Adresse e-mail | Mot de passe |
|---|---|
| admin@example.com | Admin@12345 |
| thomas.martin@example.com | Admin@12345 |
| sophie.dupont@example.com | Admin@12345 |

## Documentation de l'API

Swagger UI : http://localhost:8080/swagger-ui/index.html

## Tests

```sh
mvn test
```

## Base de données

L'application utilise une base H2 en mémoire, créée à chaque démarrage et effacée à l'arrêt.
Elle est remplie automatiquement par le script `src/main/resources/init.sql`, qui génère plus de 100 000 personnes avec leurs CV.
