package com.pipeline.controller;

import com.pipeline.model.Certification;
import com.pipeline.service.CertificationService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class DashboardController {
    @FXML private TableView<Certification> certificationTable;
    @FXML private TableColumn<Certification, Number> idColumn;
    @FXML private TableColumn<Certification, String> studentColumn, titleColumn, issuerColumn, codeColumn;
    @FXML private TableColumn<Certification, LocalDate> dateColumn;
    @FXML private TextField studentField, titleField, issuerField, codeField;
    @FXML private DatePicker dateField;
    @FXML private TextArea inspector;
    @FXML private Label statusLabel;

    private final CertificationService service = new CertificationService();
    private int editingId;

    @FXML private void initialize() {
        idColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()));
        studentColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStudentName()));
        titleColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTitle()));
        issuerColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIssuer()));
        dateColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getObtainedDate()));
        codeColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCredentialCode()));
        certificationTable.getSelectionModel().selectedItemProperty().addListener((o, old, value) -> fillForm(value));
        reload();
        showScenario("Démarrage", "Bienvenue. Choisissez une démonstration ou gérez les certifications.");
    }

    @FXML private void reload() {
        try { certificationTable.setItems(FXCollections.observableArrayList(service.getAll())); statusLabel.setText("Données chargées."); }
        catch (SQLException e) { statusLabel.setText("MySQL indisponible. Vérifiez db/schema.sql et les paramètres DB."); }
    }

    @FXML private void saveCertification() {
        try {
            service.save(editingId, studentField.getText(), titleField.getText(), issuerField.getText(), dateField.getValue(), codeField.getText());
            clearForm(); reload(); statusLabel.setText("Certification enregistrée.");
        } catch (IllegalArgumentException e) { statusLabel.setText(e.getMessage()); }
        catch (SQLException e) { statusLabel.setText("Erreur MySQL : vérifiez la connexion et la base."); }
    }

    @FXML private void deleteCertification() {
        Certification selected = certificationTable.getSelectionModel().getSelectedItem();
        if (selected == null) { statusLabel.setText("Sélectionnez une certification dans le tableau."); return; }
        try { service.delete(selected.getId()); clearForm(); reload(); statusLabel.setText("Certification supprimée."); }
        catch (SQLException e) { statusLabel.setText("Suppression impossible : vérifiez MySQL."); }
    }

    @FXML private void clearForm() { editingId = 0; studentField.clear(); titleField.clear(); issuerField.clear(); codeField.clear(); dateField.setValue(null); certificationTable.getSelectionModel().clearSelection(); }

    private void fillForm(Certification c) {
        if (c == null) return;
        editingId = c.getId(); studentField.setText(c.getStudentName()); titleField.setText(c.getTitle());
        issuerField.setText(c.getIssuer()); dateField.setValue(c.getObtainedDate()); codeField.setText(c.getCredentialCode());
    }

    @FXML private void demoGet() { showScenario("Simulation GET", "GET\nLes paramètres sont visibles dans l’URL.\nDans cette application de bureau, cette étape est simulée."); }
    @FXML private void demoPost() { showScenario("Simulation POST", "POST\nLes données sont envoyées dans le corps d’une requête HTTP.\nAucune requête réseau n’est exécutée."); }
    @FXML private void demoForward() { showScenario("Simulation Forward", "Forward\nLe serveur transmettrait la même requête à une vue.\nIci, un changement d’écran est simulé localement."); }
    @FXML private void demoRedirect() { showScenario("Simulation Redirect et Session", "Redirect + Session\nUne redirection créerait une seconde requête et la session garderait certaines données.\nCe comportement est illustré, pas exécuté par un serveur."); }

    private void showScenario(String title, String text) {
        inspector.setText(title + "\n\n1. Interface JavaFX\n2. Action utilisateur\n3. Contrôleur JavaFX\n4. Service applicatif\n5. Repository JDBC (pour les données)\n6. Résultat affiché dans la fenêtre\n\n" + text);
    }
}
