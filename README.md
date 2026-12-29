# AutoLoc

AutoLoc est une API REST de gestion de location de véhicules. Le module [`autoloc-api`](autoloc-api/) utilise Java, Spring Boot et MySQL.

## Prérequis

- Un JDK 17. Si Java est introuvable dans le terminal, définissez `JAVA_HOME` sur le dossier d’installation du JDK.
- Un serveur MySQL démarré sur `localhost:3306` et un compte ayant accès à la base `autoloc_db`. Si la base n’existe pas, créez-la ou utilisez un compte autorisé à la créer.
- Un accès à Maven Central lors du premier démarrage pour que le Maven Wrapper télécharge Maven et les dépendances.

## Démarrer l’API sous Windows

Depuis la racine du dépôt, ouvrez PowerShell et renseignez les identifiants de votre compte MySQL. Les variables d’environnement remplacent les valeurs de `application.properties` pour cette session.

```powershell
cd autoloc-api
$mysqlCredential = Get-Credential -Message 'Saisissez les identifiants du compte MySQL'
$env:SPRING_DATASOURCE_USERNAME = $mysqlCredential.UserName
$env:SPRING_DATASOURCE_PASSWORD = $mysqlCredential.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

Si MySQL utilise un autre hôte ou port, définissez aussi `SPRING_DATASOURCE_URL` avant le démarrage. L’URL par défaut est `jdbc:mysql://localhost:3306/autoloc_db?createDatabaseIfNotExist=true`.

## Explorer l’API avec Swagger

Une fois l’application démarrée, ouvrez [Swagger UI](http://localhost:8081/api/swagger-ui.html) pour consulter et tester les routes REST.
