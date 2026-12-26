# StageTrack

Une application pour suivre ses candidatures de stage et savoir qui relancer aujourd'hui.

## Fonctions

- Ajouter, modifier, supprimer, filtrer et rechercher des candidatures
- Inscription et connexion ; chacun ne voit que ses propres données
- Liste des entreprises à relancer et rappel par e-mail chaque matin
- Recherche d'offres de stage en France avec l'API Adzuna, sans compte, puis suivi en un clic
- Statistiques : taux de réponse, répartition par statut, envois par mois
- Démonstration sans compte, effacée après 24 heures

## Technologies

| Partie | Outils |
|---|---|
| API | Java 17, Spring Boot 4, Spring Security (JWT), Spring Data JPA |
| Base de données | PostgreSQL, migrations Flyway (H2 en développement) |
| Interface | React 19, TypeScript, Vite |
| Tests | JUnit, MockMvc et Mockito sur un vrai PostgreSQL ; Vitest |
| Livraison | Docker, GitHub Actions |

## Lancer le projet

**Sans rien installer d'autre que Java 17** (les données vont dans le dossier `donnees`) :

```
./mvnw spring-boot:run
```

Sous Windows : `.\mvnw.cmd spring-boot:run`. Ouvrez ensuite http://localhost:8080.

**Avec Docker et PostgreSQL** : copiez `.env.example` vers `.env`, remplissez les deux valeurs, puis :

```
docker compose up --build
```

**Pour activer la recherche d'offres** : créez une clé gratuite sur https://developer.adzuna.com, copiez `secrets.properties.exemple` vers `secrets.properties` et collez-y les deux valeurs.

**Les tests** : `./mvnw verify`

## API

La documentation Swagger est sur http://localhost:8080/docs.

| Méthode | Adresse | Rôle |
|---|---|---|
| POST | `/api/auth/inscription`, `/connexion`, `/demo` | Obtenir un jeton |
| GET | `/api/candidatures?statut=&recherche=` | Lister, filtrer, chercher |
| POST | `/api/candidatures` | Ajouter |
| GET, PUT, DELETE | `/api/candidatures/{id}` | Lire, modifier, supprimer |
| POST | `/api/candidatures/{id}/relance` | Noter une relance et repousser le rappel de 7 jours |
| GET | `/api/offres?quoi=&ou=&stage=&page=` | Chercher une offre (public) |
| GET | `/api/statistiques` | Statistiques |

## Organisation du code

```
src/main/java/com/stagetrack/api
  candidature    les candidatures : contrôleur, service, base de données
  utilisateur    inscription, connexion, jetons
  offre          la recherche chez Adzuna : client, cache, limite d'appels
  statistiques   les calculs du tableau de bord
  relance        l'e-mail du matin
  demo           les comptes de démonstration
  erreur         le format commun des erreurs
  config         sécurité, horloge, documentation
src/main/resources/db/migration   les tables (SQL)
frontend         l'interface React
```

## Choix techniques

- **L'identité vient du jeton, jamais de la requête.** Chaque recherche en base inclut le propriétaire : demander la candidature d'un autre donne 404.
- **Flyway crée les tables, Hibernate vérifie.** Le schéma est versionné et relu comme du code.
- **Les tests utilisent PostgreSQL**, la même base qu'en ligne, et non un remplaçant.
- **L'interface est servie par Spring Boot** : une seule application à mettre en ligne et pas de réglage CORS.
- **La clé Adzuna reste sur le serveur.** Les résultats sont gardés 15 minutes en mémoire, les appels sont limités, et une panne d'Adzuna ne bloque pas le reste.

## Variables d'environnement

| Nom | Rôle |
|---|---|
| `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | PostgreSQL, au format `jdbc:postgresql://hôte:5432/base` |
| `JWT_SECRET` | Clé des jetons, 32 caractères minimum |
| `ADZUNA_APP_ID`, `ADZUNA_APP_KEY` | Facultatif : recherche d'offres |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD`, `MAIL_FROM` | Facultatif : envoi des rappels |
| `PORT` | Facultatif : 8080 par défaut |

## Mise en ligne

Le fichier `render.yaml` décrit l'hébergement : l'application sur Render (image Docker), la base PostgreSQL chez Neon. Les mots de passe et les clés sont saisis dans Render, jamais dans le dépôt.
