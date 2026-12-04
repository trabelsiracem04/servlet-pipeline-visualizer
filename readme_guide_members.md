# Guide de présentation — version JavaFX

## Idée

Cette application de bureau JavaFX montre une fenêtre MVC et un petit gestionnaire CRUD de certifications. Les scénarios GET, POST, Forward et Redirect sont des simulations d'apprentissage : aucun serveur Web n'est démarré.

## Parcours des fichiers

- `PipelineApplication.java` ouvre la fenêtre `Stage` et charge le FXML.
- `view/dashboard.fxml` décrit les contrôles JavaFX; il peut être modifié dans Scene Builder.
- `controller/DashboardController.java` reçoit les événements des boutons et met à jour la fenêtre.
- `service/CertificationService.java` vérifie les champs avant une opération.
- `repository/CertificationRepository.java` exécute le SQL avec JDBC.
- `model/Certification.java` contient les données d'une certification.
- `view/css/app.css` contient les styles JavaFX.

## Architecture MVC expliquée simplement

1. **Model** : les données d'une certification.
2. **View** : la fenêtre décrite avec FXML et stylée par CSS JavaFX.
3. **Controller** : le code qui répond aux clics.
4. **Service** : les règles de validation.
5. **Repository** : la lecture et l'écriture en base.

## Fonctionnalités à présenter

- Les quatre boutons de scénario affichent les concepts HTTP dans l'inspecteur, sans exécuter de trafic réseau.
- `TableView` affiche les certifications retournées par MySQL.
- Le formulaire permet d'ajouter une ligne; sélectionner une ligne permet de la modifier; le bouton supprimer efface la sélection.
- `DatePicker`, `TextField`, `Button`, `TextArea`, `BorderPane`, `VBox`, `HBox`, `GridPane` et `SplitPane` illustrent les contrôles JavaFX.

## Lancement

Préparer MySQL avec `db/schema.sql`, puis lancer `mvn javafx:run`. En cas d'identifiants différents, configurer `db.url`, `db.user` et `db.password` comme propriétés JVM.
