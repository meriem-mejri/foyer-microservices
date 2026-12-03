# Démonstration des cinq pannes

Prérequis : Docker Desktop, Python 3, Maven, Java et le Config Server du projet sur le port 8888.

Depuis la racine du dépôt :

```powershell
python -X utf8 tests/resilience/run.py
```

Rejouer une seule panne avec `--scenario latence` par exemple. Utiliser `--help` pour afficher les choix.

Ouvrir ensuite `tests/resilience/rapport.html` dans un navigateur. Le script renvoie un code non nul si un scénario échoue. Le journal du dernier démarrage est dans `tests/resilience/reservation.log`.

Lancer MySQL et Axon dans le projet Docker `foyer-resilience-demo` dédié. Utiliser des réponses fictives pour Étudiants et Hébergement et une instance Réservations sur un port temporaire. Le scénario MySQL crée une réservation fictive dans cette base dédiée, puis vérifie la reprise. Le script arrête ses processus et ses conteneurs après le test. Les volumes de démonstration et leurs événements sont conservés pour les prochaines exécutions.

Le scénario « service indisponible » simule un HTTP 503. Le scénario « erreur réseau » utilise un port local réservé sur lequel aucun serveur n'écoute.
