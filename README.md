# Visualiseur pédagogique JavaFX

Application desktop destinée aux débutants. Toute l'interface active est réalisée avec JavaFX, FXML et CSS JavaFX. Scene Builder peut ouvrir et modifier `dashboard.fxml`.

## Fonctionnalités

- Simulations pédagogiques des notions GET, POST, Forward et Redirect + Session. Elles sont illustratives : l'application ne lance pas de serveur Web.
- Gestion des certifications : affichage dans un `TableView`, ajout, modification et suppression.
- Architecture MVC simplifiée : `model`, `view` (FXML/CSS), `controller`, `service` et `repository`.

## Arborescence active

```text
src/main/java/com/pipeline/
├── PipelineApplication.java
├── model/Certification.java
├── controller/DashboardController.java
├── service/CertificationService.java
└── repository/CertificationRepository.java
src/main/resources/com/pipeline/view/
├── dashboard.fxml
└── css/app.css
db/schema.sql
```

Le dossier web et les anciennes servlets sont conservés comme référence historique; Maven les exclut de la compilation et construit un JAR JavaFX. Ils ne font pas partie de l'application active. Leur retrait définitif demande une validation, car l'opération de nettoyage a été bloquée par le contrôle automatique.

## Préparer la base de données

1. Installer Java 17+, Maven et MySQL.
2. Exécuter `db/schema.sql` dans MySQL.
3. Par défaut, l'application utilise `jdbc:mysql://localhost:3306/servlet_pipeline_db`, utilisateur `root`, mot de passe vide.
4. Si nécessaire, fournir les paramètres JDBC dans les propriétés JVM `db.url`, `db.user` et `db.password`.

## Lancer

```powershell
mvn javafx:run
```

La dépendance JavaFX inclut les composants Controls et FXML. Ouvrir `src/main/resources/com/pipeline/view/dashboard.fxml` dans Scene Builder pour modifier l'écran. Les événements FXML renvoient aux méthodes annotées `@FXML` de `DashboardController`.

## Parcours du code

- `Certification` décrit les données affichées.
- `DashboardController` reçoit les clics et met à jour l'écran JavaFX.
- `CertificationService` valide les champs du formulaire.
- `CertificationRepository` exécute les requêtes JDBC paramétrées.
- `dashboard.fxml` définit la fenêtre et ses contrôles.
- `css/app.css` définit les couleurs et styles JavaFX.

La base de données doit être disponible pour les fonctions CRUD. Les simulations de scénarios restent utilisables sans MySQL.
