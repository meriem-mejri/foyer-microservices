# Analyse SonarQube locale

Depuis la racine du projet, démarrer Docker Desktop puis lancer le serveur SonarQube dédié.

```powershell
docker compose -p foyer-quality -f quality/compose.yml up -d
```

Ouvrir http://localhost:9001. Au premier démarrage, se connecter avec les identifiants initiaux SonarQube, modifier le mot de passe, créer le projet local avec la clé `foyer-microservices` et générer un jeton d’analyse limité à ce projet.

Depuis le même terminal PowerShell, saisir le jeton à l’invite et lancer l’analyse du projet Maven depuis le POM parent.

```powershell
$env:SONAR_HOST_URL = 'http://localhost:9001'
$env:SONAR_TOKEN = Read-Host 'Jeton SonarQube du projet' -MaskInput
mvn -B test org.sonarsource.scanner.maven:sonar-maven-plugin:5.5.0.6356:sonar '-Dsonar.projectKey=foyer-microservices' '-Dsonar.projectName=Foyer microservices' '-Dsonar.maven.scanAll=true'
Remove-Item Env:SONAR_TOKEN
```

Ouvrir http://localhost:9001/dashboard?id=foyer-microservices après le traitement de l’analyse pour consulter le Quality Gate et les résultats par module. Le serveur de démonstration utilise sa base H2 embarquée et conserve ses données dans les volumes Docker.
