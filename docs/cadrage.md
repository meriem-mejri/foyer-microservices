# Cadrage du projet Foyer universitaire

## Références

- Énoncé du DS Architecture des composants et grille d’évaluation.
- Archive `tpFoyer.zip`, code source du monolithe Spring Boot `tpFoyer-17`.
- Le projet est cadré à partir de l’énoncé du DS, de la grille et de l’analyse du code d’origine. Aucun cahier des charges distinct n’a été fourni pour ce projet.

## Objectif

Faire évoluer la gestion des réservations de chambres d’un foyer universitaire vers trois microservices autonomes. Démontrer un parcours allant de la création d’un étudiant à la réservation d’une chambre, puis à sa consultation.

## Périmètre fonctionnel

| Service | Données gérées | Port local | Base MySQL prévue |
|---|---|---:|---|
| `etudiant-service` | Étudiants | 8081 | `etudiant_db` |
| `hebergement-service` | Foyers, blocs et chambres | 8082 | `hebergement_db` |
| `reservation-service` | Réservations et références aux étudiants et aux chambres | 8083 | `reservation_db` |

L’entité `Universite` est hors du périmètre retenu. Les relations entre foyer, bloc et chambre restent dans le service Hébergement. Le service Réservation consulte les API des deux autres services par REST synchrone. Avant de migrer la réservation, vérifier la relation du monolithe avec les étudiants et décider de la représentation d’une réservation individuelle ou de groupe.

## Étapes de validation

1. Vérifier le démarrage indépendant des trois modules Spring Boot.
2. Créer un étudiant via REST, le retrouver par son identifiant et vérifier la ligne dans la base MySQL dédiée.
3. Préparer une chambre et valider une réservation à partir de données de test. Vérifier notamment le refus d’une réservation lorsque la dernière place est prise.
4. Intégrer Config Server, Eureka et la Gateway, puis démontrer l’équilibrage et la résilience des appels.
5. Démontrer les métriques, les traces et CQRS avec Axon Server dans Docker et MySQL. Préparer les preuves Frontend et SonarQube pour le volet excellence.

## État de départ

Le squelette Maven des trois services a compilé et a été publié sur `main` au commit `0248cb6`. Le service étudiant a répondu `UP` sur le port 8081. Le projet Jira est relié au dépôt GitHub. La tâche « Migrer la gestion des étudiants » servira à suivre la première migration métier à partir de sa clé Jira réelle.
