package com.gestionlocation.view.fx;

import com.gestionlocation.controller.ClientController;
import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.exception.NotFoundException;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.control.Alert.AlertType;

import java.util.List;

public class ClientViewFX {

    private final ClientController controller = new ClientController();
    private final BorderPane view = new BorderPane();
    private final TableView<ClientRow> table = new TableView<>();
    private final ObservableList<ClientRow> tableData = FXCollections.observableArrayList();
    private final TextField tfNom = new TextField();
    private final TextField tfPrenom = new TextField();
    private final TextField tfEmail = new TextField();
    private final TextField tfTelephone = new TextField();
    private final TextField tfSearch = new TextField();
    private Integer selectedId;

    public ClientViewFX() {
        tfNom.setPromptText("Nom");
        tfPrenom.setPromptText("Prénom");
        tfEmail.setPromptText("Email");
        tfTelephone.setPromptText("Téléphone");
        tfSearch.setPromptText("Rechercher par nom, prénom, email…");
        tfSearch.getStyleClass().add("search-field");

        TableColumn<ClientRow, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idClient"));
        colId.setPrefWidth(60);
        TableColumn<ClientRow, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(120);
        TableColumn<ClientRow, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPrenom.setPrefWidth(120);
        TableColumn<ClientRow, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);
        TableColumn<ClientRow, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colTel.setPrefWidth(120);
        table.getColumns().addAll(colId, colNom, colPrenom, colEmail, colTel);
        table.setItems(tableData);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.getSelectionModel().selectedItemProperty().addListener((obs, prev, row) -> {
            if (row != null) {
                selectedId = row.getIdClient();
                tfNom.setText(row.getNom());
                tfPrenom.setText(row.getPrenom());
                tfEmail.setText(row.getEmail());
                tfTelephone.setText(row.getTelephone() != null ? row.getTelephone() : "");
            }
        });
        table.getStyleClass().add("table-view");

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.getChildren().addAll(new Label("Recherche :"), tfSearch, createButton("Rechercher", "primary", this::doSearch));

        VBox tableBox = new VBox(12);
        tableBox.getChildren().addAll(searchBar, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.add(new Label("Nom :"), 0, 0);
        form.add(tfNom, 1, 0);
        form.add(new Label("Prénom :"), 0, 1);
        form.add(tfPrenom, 1, 1);
        form.add(new Label("Email :"), 0, 2);
        form.add(tfEmail, 1, 2);
        form.add(new Label("Téléphone :"), 0, 3);
        form.add(tfTelephone, 1, 3);
        form.getStyleClass().add("card");
        Label[] formLabels = form.getChildren().stream()
            .filter(n -> n instanceof Label)
            .map(n -> (Label) n)
            .toArray(Label[]::new);
        for (Label l : formLabels) l.getStyleClass().add("form-label");

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(
            createButton("Ajouter", "primary", this::doAdd),
            createButton("Modifier", null, this::doUpdate),
            createButton("Supprimer", "danger", this::doDelete)
        );

        VBox rightPanel = new VBox(16);
        Label formTitle = new Label("Formulaire");
        formTitle.getStyleClass().add("section-title");
        rightPanel.getChildren().addAll(formTitle, form, buttons);
        rightPanel.setPadding(new Insets(0, 0, 0, 20));
        rightPanel.setMinWidth(308);
        rightPanel.setMaxWidth(352);

        view.setCenter(tableBox);
        view.setRight(rightPanel);
        view.setPadding(new Insets(0));
        BorderPane.setMargin(rightPanel, new Insets(0, 0, 0, 16));

        refresh();
    }

    private Button createButton(String text, String styleClass, Runnable action) {
        Button b = new Button(text);
        if (styleClass != null) b.getStyleClass().add(styleClass);
        b.setOnAction(e -> action.run());
        return b;
    }

    public javafx.scene.layout.Region getView() {
        return view;
    }

    public void refresh() {
        loadTable(controller.getAllClients());
        clearForm();
    }

    private void loadTable(List<ClientDTO> list) {
        tableData.clear();
        for (ClientDTO dto : list) {
            tableData.add(new ClientRow(
                dto.getIdClient(),
                dto.getNom(),
                dto.getPrenom(),
                dto.getEmail(),
                dto.getTelephone() != null ? dto.getTelephone() : ""
            ));
        }
    }

    private void clearForm() {
        selectedId = null;
        table.getSelectionModel().clearSelection();
        tfNom.clear();
        tfPrenom.clear();
        tfEmail.clear();
        tfTelephone.clear();
    }

    private void doSearch() {
        loadTable(controller.searchClients(tfSearch.getText()));
    }

    private void doAdd() {
        ClientDTO dto = new ClientDTO();
        dto.setNom(tfNom.getText());
        dto.setPrenom(tfPrenom.getText());
        dto.setEmail(tfEmail.getText());
        dto.setTelephone(tfTelephone.getText());
        try {
            controller.addClient(dto);
            showInfo("Client ajouté.");
            refresh();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doUpdate() {
        if (selectedId == null) {
            showWarning("Sélectionnez un client à modifier.");
            return;
        }
        ClientDTO dto = new ClientDTO();
        dto.setIdClient(selectedId);
        dto.setNom(tfNom.getText());
        dto.setPrenom(tfPrenom.getText());
        dto.setEmail(tfEmail.getText());
        dto.setTelephone(tfTelephone.getText());
        try {
            controller.updateClient(dto);
            showInfo("Client mis à jour.");
            refresh();
        } catch (NotFoundException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doDelete() {
        if (selectedId == null) {
            showWarning("Sélectionnez un client à supprimer.");
            return;
        }
        if (!showConfirm("Supprimer ce client ?")) return;
        try {
            controller.deleteClient(selectedId);
            showInfo("Client supprimé.");
            refresh();
        } catch (NotFoundException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void showInfo(String msg) {
        new Alert(AlertType.INFORMATION, msg).showAndWait();
    }

    private void showWarning(String msg) {
        new Alert(AlertType.WARNING, msg).showAndWait();
    }

    private void showError(String msg) {
        new Alert(AlertType.ERROR, msg).showAndWait();
    }

    private boolean showConfirm(String msg) {
        return new Alert(AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO).showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Table row model for TableView */
    public static class ClientRow {
        private final SimpleIntegerProperty idClient;
        private final SimpleStringProperty nom, prenom, email, telephone;

        public ClientRow(int id, String nom, String prenom, String email, String telephone) {
            this.idClient = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom != null ? nom : "");
            this.prenom = new SimpleStringProperty(prenom != null ? prenom : "");
            this.email = new SimpleStringProperty(email != null ? email : "");
            this.telephone = new SimpleStringProperty(telephone != null ? telephone : "");
        }

        public int getIdClient() { return idClient.get(); }
        public String getNom() { return nom.get(); }
        public String getPrenom() { return prenom.get(); }
        public String getEmail() { return email.get(); }
        public String getTelephone() { return telephone.get(); }
    }
}
