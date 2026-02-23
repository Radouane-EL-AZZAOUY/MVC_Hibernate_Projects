package com.gestionlocation.view.fx;

import com.gestionlocation.controller.MaterielController;
import com.gestionlocation.dto.MaterielDTO;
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

public class MaterielViewFX {

    private static final String[] ETATS = { "Disponible", "Loué", "Maintenance" };

    private final MaterielController controller = new MaterielController();
    private final BorderPane view = new BorderPane();
    private final TableView<MaterielRow> table = new TableView<>();
    private final ObservableList<MaterielRow> tableData = FXCollections.observableArrayList();
    private final TextField tfNom = new TextField();
    private final TextField tfCategorie = new TextField();
    private final TextField tfQuantite = new TextField("0");
    private final ComboBox<String> comboEtat = new ComboBox<>(FXCollections.observableArrayList(ETATS));
    private final TextField tfSearch = new TextField();
    private Integer selectedId;

    public MaterielViewFX() {
        tfNom.setPromptText("Nom");
        tfCategorie.setPromptText("Catégorie");
        tfQuantite.setPromptText("Quantité");
        comboEtat.getSelectionModel().selectFirst();
        tfSearch.setPromptText("Rechercher…");
        tfSearch.getStyleClass().add("search-field");

        TableColumn<MaterielRow, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idMateriel"));
        colId.setPrefWidth(60);
        TableColumn<MaterielRow, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(140);
        TableColumn<MaterielRow, String> colCat = new TableColumn<>("Catégorie");
        colCat.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colCat.setPrefWidth(120);
        TableColumn<MaterielRow, Number> colQte = new TableColumn<>("Qté dispo");
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantiteDisponible"));
        colQte.setPrefWidth(80);
        TableColumn<MaterielRow, String> colEtat = new TableColumn<>("État");
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));
        colEtat.setPrefWidth(100);
        table.getColumns().addAll(colId, colNom, colCat, colQte, colEtat);
        table.setItems(tableData);
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.getSelectionModel().selectedItemProperty().addListener((obs, prev, row) -> {
            if (row != null) {
                selectedId = row.getIdMateriel();
                tfNom.setText(row.getNom());
                tfCategorie.setText(row.getCategorie());
                tfQuantite.setText(String.valueOf(row.getQuantiteDisponible()));
                comboEtat.getSelectionModel().select(row.getEtat());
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
        form.add(new Label("Catégorie :"), 0, 1);
        form.add(tfCategorie, 1, 1);
        form.add(new Label("Quantité dispo :"), 0, 2);
        form.add(tfQuantite, 1, 2);
        form.add(new Label("État :"), 0, 3);
        form.add(comboEtat, 1, 3);
        form.getStyleClass().add("card");
        form.getChildren().stream().filter(n -> n instanceof Label).map(n -> (Label) n).forEach(l -> l.getStyleClass().add("form-label"));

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
        loadTable(controller.getAllMateriel());
        clearForm();
    }

    private void loadTable(List<MaterielDTO> list) {
        tableData.clear();
        for (MaterielDTO dto : list) {
            tableData.add(new MaterielRow(
                dto.getIdMateriel(),
                dto.getNom(),
                dto.getCategorie(),
                dto.getQuantiteDisponible(),
                dto.getEtat() != null ? dto.getEtat() : "Disponible"
            ));
        }
    }

    private void clearForm() {
        selectedId = null;
        table.getSelectionModel().clearSelection();
        tfNom.clear();
        tfCategorie.clear();
        tfQuantite.setText("0");
        comboEtat.getSelectionModel().selectFirst();
    }

    private void doSearch() {
        loadTable(controller.searchMateriel(tfSearch.getText()));
    }

    private void doAdd() {
        MaterielDTO dto = new MaterielDTO();
        dto.setNom(tfNom.getText());
        dto.setCategorie(tfCategorie.getText());
        try {
            dto.setQuantiteDisponible(Integer.parseInt(tfQuantite.getText().trim()));
        } catch (NumberFormatException e) {
            showWarning("Quantité invalide.");
            return;
        }
        dto.setEtat(comboEtat.getSelectionModel().getSelectedItem());
        try {
            controller.addMateriel(dto);
            showInfo("Matériel ajouté.");
            refresh();
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doUpdate() {
        if (selectedId == null) {
            showWarning("Sélectionnez un matériel à modifier.");
            return;
        }
        MaterielDTO dto = new MaterielDTO();
        dto.setIdMateriel(selectedId);
        dto.setNom(tfNom.getText());
        dto.setCategorie(tfCategorie.getText());
        try {
            dto.setQuantiteDisponible(Integer.parseInt(tfQuantite.getText().trim()));
        } catch (NumberFormatException e) {
            showWarning("Quantité invalide.");
            return;
        }
        dto.setEtat(comboEtat.getSelectionModel().getSelectedItem());
        try {
            controller.updateMateriel(dto);
            showInfo("Matériel mis à jour.");
            refresh();
        } catch (NotFoundException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doDelete() {
        if (selectedId == null) {
            showWarning("Sélectionnez un matériel à supprimer.");
            return;
        }
        if (!showConfirm("Supprimer ce matériel ?")) return;
        try {
            controller.deleteMateriel(selectedId);
            showInfo("Matériel supprimé.");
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

    public static class MaterielRow {
        private final SimpleIntegerProperty idMateriel;
        private final SimpleStringProperty nom, categorie, etat;
        private final SimpleIntegerProperty quantiteDisponible;

        public MaterielRow(int id, String nom, String categorie, int qte, String etat) {
            this.idMateriel = new SimpleIntegerProperty(id);
            this.nom = new SimpleStringProperty(nom != null ? nom : "");
            this.categorie = new SimpleStringProperty(categorie != null ? categorie : "");
            this.quantiteDisponible = new SimpleIntegerProperty(qte);
            this.etat = new SimpleStringProperty(etat != null ? etat : "Disponible");
        }

        public int getIdMateriel() { return idMateriel.get(); }
        public String getNom() { return nom.get(); }
        public String getCategorie() { return categorie.get(); }
        public int getQuantiteDisponible() { return quantiteDisponible.get(); }
        public String getEtat() { return etat.get(); }
    }
}
