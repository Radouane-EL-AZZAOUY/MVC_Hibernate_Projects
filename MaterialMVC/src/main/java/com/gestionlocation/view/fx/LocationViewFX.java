package com.gestionlocation.view.fx;

import com.gestionlocation.controller.ClientController;
import com.gestionlocation.controller.LocationController;
import com.gestionlocation.controller.MaterielController;
import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.dto.LocationDTO;
import com.gestionlocation.dto.MaterielDTO;
import com.gestionlocation.exception.BusinessException;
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
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;

public class LocationViewFX {

    private final LocationController locationController = new LocationController();
    private final ClientController clientController = new ClientController();
    private final MaterielController materielController = new MaterielController();

    private final BorderPane view = new BorderPane();
    private final TableView<LocationRow> tableEnCours = new TableView<>();
    private final ObservableList<LocationRow> dataEnCours = FXCollections.observableArrayList();
    private final TableView<LocationRow> tableRetards = new TableView<>();
    private final ObservableList<LocationRow> dataRetards = FXCollections.observableArrayList();
    private final TableView<LocationRowHisto> tableHistorique = new TableView<>();
    private final ObservableList<LocationRowHisto> dataHistorique = FXCollections.observableArrayList();

    private final ComboBox<ClientDTO> comboClient = new ComboBox<>();
    private final ComboBox<MaterielDTO> comboMateriel = new ComboBox<>();
    private final DatePicker dpDateLocation = new DatePicker();
    private final DatePicker dpDateRetourPrevue = new DatePicker();
    private Integer selectedLocationId;

    public LocationViewFX() {
        comboClient.setConverter(new StringConverter<>() {
            @Override
            public String toString(ClientDTO c) { return c != null ? c.toString() : ""; }
            @Override
            public ClientDTO fromString(String s) { return null; }
        });
        comboMateriel.setConverter(new StringConverter<>() {
            @Override
            public String toString(MaterielDTO m) { return m != null ? m.toString() : ""; }
            @Override
            public MaterielDTO fromString(String s) { return null; }
        });
        dpDateLocation.setValue(LocalDate.now());
        dpDateRetourPrevue.setValue(LocalDate.now().plusDays(7));

        buildTable(tableEnCours, dataEnCours, false);
        tableEnCours.getSelectionModel().selectedItemProperty().addListener((obs, prev, row) -> {
            selectedLocationId = row != null ? row.getIdLocation() : null;
        });

        buildTable(tableRetards, dataRetards, false);
        buildTableHistorique();

        Tab tabEnCours = new Tab("Locations en cours", wrapTable(tableEnCours));
        Tab tabRetards = new Tab("Retards", wrapTable(tableRetards));
        Tab tabHisto = new Tab("Historique", wrapTable(tableHistorique));
        TabPane tabs = new TabPane(tabEnCours, tabRetards, tabHisto);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.add(new Label("Client :"), 0, 0);
        form.add(comboClient, 1, 0);
        form.add(new Label("Matériel :"), 0, 1);
        form.add(comboMateriel, 1, 1);
        form.add(new Label("Date location :"), 0, 2);
        form.add(dpDateLocation, 1, 2);
        form.add(new Label("Retour prévu :"), 0, 3);
        form.add(dpDateRetourPrevue, 1, 3);
        form.getStyleClass().add("card");
        form.getChildren().stream().filter(n -> n instanceof Label).map(n -> (Label) n).forEach(l -> l.getStyleClass().add("form-label"));

        VBox topCard = new VBox(16);
        Label title = new Label("Nouvelle location");
        title.getStyleClass().add("section-title");
        Button btnCreer = createButton("Effectuer la location", "primary", this::doCreerLocation);
        topCard.getChildren().addAll(title, form, btnCreer);
        topCard.setPadding(new Insets(16));
        topCard.getStyleClass().add("card");

        HBox southBar = new HBox(10);
        southBar.setAlignment(Pos.CENTER_LEFT);
        southBar.getChildren().add(createButton("Enregistrer le retour (location sélectionnée)", "primary", this::doEnregistrerRetour));

        VBox scrollContent = new VBox(16);
        scrollContent.getChildren().addAll(topCard, tabs, southBar);
        tabs.setMinHeight(360);
        scrollContent.setPadding(new Insets(0));

        ScrollPane scrollPane = new ScrollPane(scrollContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("scroll-pane");

        view.setCenter(scrollPane);
        view.setPadding(new Insets(0));

        refresh();
    }

    private void buildTable(TableView<LocationRow> tv, ObservableList<LocationRow> data, boolean withRetourReel) {
        tv.getColumns().clear();
        TableColumn<LocationRow, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idLocation"));
        colId.setPrefWidth(50);
        TableColumn<LocationRow, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colClient.setPrefWidth(140);
        TableColumn<LocationRow, String> colMateriel = new TableColumn<>("Matériel");
        colMateriel.setCellValueFactory(new PropertyValueFactory<>("nomMateriel"));
        colMateriel.setPrefWidth(140);
        TableColumn<LocationRow, String> colDateLoc = new TableColumn<>("Date location");
        colDateLoc.setCellValueFactory(new PropertyValueFactory<>("dateLocation"));
        colDateLoc.setPrefWidth(110);
        TableColumn<LocationRow, String> colRetourPrevu = new TableColumn<>("Retour prévu");
        colRetourPrevu.setCellValueFactory(new PropertyValueFactory<>("dateRetourPrevue"));
        colRetourPrevu.setPrefWidth(110);
        TableColumn<LocationRow, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(90);
        tv.getColumns().addAll(colId, colClient, colMateriel, colDateLoc, colRetourPrevu, colStatut);
        tv.setItems(data);
        tv.getStyleClass().add("table-view");
    }

    private void buildTableHistorique() {
        tableHistorique.getColumns().clear();
        TableColumn<LocationRowHisto, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idLocation"));
        colId.setPrefWidth(50);
        TableColumn<LocationRowHisto, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colClient.setPrefWidth(120);
        TableColumn<LocationRowHisto, String> colMateriel = new TableColumn<>("Matériel");
        colMateriel.setCellValueFactory(new PropertyValueFactory<>("nomMateriel"));
        colMateriel.setPrefWidth(120);
        TableColumn<LocationRowHisto, String> colDateLoc = new TableColumn<>("Date location");
        colDateLoc.setCellValueFactory(new PropertyValueFactory<>("dateLocation"));
        colDateLoc.setPrefWidth(100);
        TableColumn<LocationRowHisto, String> colRetourPrevu = new TableColumn<>("Retour prévu");
        colRetourPrevu.setCellValueFactory(new PropertyValueFactory<>("dateRetourPrevue"));
        colRetourPrevu.setPrefWidth(100);
        TableColumn<LocationRowHisto, String> colRetourReel = new TableColumn<>("Retour réel");
        colRetourReel.setCellValueFactory(new PropertyValueFactory<>("dateRetourReelle"));
        colRetourReel.setPrefWidth(100);
        TableColumn<LocationRowHisto, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setPrefWidth(80);
        tableHistorique.getColumns().addAll(colId, colClient, colMateriel, colDateLoc, colRetourPrevu, colRetourReel, colStatut);
        tableHistorique.setItems(dataHistorique);
        tableHistorique.getStyleClass().add("table-view");
    }

    private Region wrapTable(TableView<?> tv) {
        VBox box = new VBox(tv);
        VBox.setVgrow(tv, Priority.ALWAYS);
        return box;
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
        loadCombos();
        loadTables();
        selectedLocationId = null;
    }

    private void loadCombos() {
        List<ClientDTO> clients = clientController.getAllClients();
        comboClient.setItems(FXCollections.observableArrayList(clients));
        comboClient.getSelectionModel().selectFirst();
        List<MaterielDTO> materiels = materielController.getAllMateriel();
        comboMateriel.setItems(FXCollections.observableArrayList(materiels));
        comboMateriel.getSelectionModel().selectFirst();
        dpDateLocation.setValue(LocalDate.now());
        dpDateRetourPrevue.setValue(LocalDate.now().plusDays(7));
    }

    private void loadTables() {
        dataEnCours.clear();
        for (LocationDTO dto : locationController.getLocationsEnCours()) {
            dataEnCours.add(toRow(dto));
        }
        dataRetards.clear();
        for (LocationDTO dto : locationController.getLocationsEnRetard()) {
            dataRetards.add(toRow(dto));
        }
        dataHistorique.clear();
        for (LocationDTO dto : locationController.getAllLocations()) {
            dataHistorique.add(toRowHisto(dto));
        }
    }

    private static LocationRow toRow(LocationDTO dto) {
        return new LocationRow(
            dto.getIdLocation(),
            dto.getNomClient() != null ? dto.getNomClient() : "-",
            dto.getNomMateriel() != null ? dto.getNomMateriel() : "-",
            dto.getDateLocation() != null ? dto.getDateLocation().toString() : "-",
            dto.getDateRetourPrevue() != null ? dto.getDateRetourPrevue().toString() : "-",
            dto.getStatut() != null ? dto.getStatut() : "-"
        );
    }

    private static LocationRowHisto toRowHisto(LocationDTO dto) {
        return new LocationRowHisto(
            dto.getIdLocation(),
            dto.getNomClient() != null ? dto.getNomClient() : "-",
            dto.getNomMateriel() != null ? dto.getNomMateriel() : "-",
            dto.getDateLocation() != null ? dto.getDateLocation().toString() : "-",
            dto.getDateRetourPrevue() != null ? dto.getDateRetourPrevue().toString() : "-",
            dto.getDateRetourReelle() != null ? dto.getDateRetourReelle().toString() : "-",
            dto.getStatut() != null ? dto.getStatut() : "-"
        );
    }

    private void doCreerLocation() {
        ClientDTO client = comboClient.getSelectionModel().getSelectedItem();
        MaterielDTO materiel = comboMateriel.getSelectionModel().getSelectedItem();
        if (client == null || materiel == null) {
            showWarning("Sélectionnez un client et un matériel.");
            return;
        }
        LocalDate dateLoc = dpDateLocation.getValue();
        LocalDate dateRetour = dpDateRetourPrevue.getValue();
        if (dateLoc == null || dateRetour == null) {
            showWarning("Renseignez les dates.");
            return;
        }
        try {
            locationController.creerLocation(client.getIdClient(), materiel.getIdMateriel(), dateLoc, dateRetour);
            showInfo("Location enregistrée.");
            refresh();
        } catch (NotFoundException | BusinessException ex) {
            showError(ex.getMessage());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void doEnregistrerRetour() {
        if (selectedLocationId == null) {
            showWarning("Sélectionnez une location en cours dans le tableau.");
            return;
        }
        try {
            locationController.enregistrerRetour(selectedLocationId, LocalDate.now());
            showInfo("Retour enregistré.");
            refresh();
        } catch (NotFoundException | BusinessException ex) {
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

    public static class LocationRow {
        private final SimpleIntegerProperty idLocation;
        private final SimpleStringProperty nomClient, nomMateriel, dateLocation, dateRetourPrevue, statut;

        public LocationRow(int id, String nomClient, String nomMateriel, String dateLoc, String dateRetour, String statut) {
            this.idLocation = new SimpleIntegerProperty(id);
            this.nomClient = new SimpleStringProperty(nomClient);
            this.nomMateriel = new SimpleStringProperty(nomMateriel);
            this.dateLocation = new SimpleStringProperty(dateLoc);
            this.dateRetourPrevue = new SimpleStringProperty(dateRetour);
            this.statut = new SimpleStringProperty(statut);
        }

        public int getIdLocation() { return idLocation.get(); }
        public String getNomClient() { return nomClient.get(); }
        public String getNomMateriel() { return nomMateriel.get(); }
        public String getDateLocation() { return dateLocation.get(); }
        public String getDateRetourPrevue() { return dateRetourPrevue.get(); }
        public String getStatut() { return statut.get(); }
    }

    public static class LocationRowHisto {
        private final SimpleIntegerProperty idLocation;
        private final SimpleStringProperty nomClient, nomMateriel, dateLocation, dateRetourPrevue, dateRetourReelle, statut;

        public LocationRowHisto(int id, String nomClient, String nomMateriel, String dateLoc, String dateRetour, String dateRetourReelle, String statut) {
            this.idLocation = new SimpleIntegerProperty(id);
            this.nomClient = new SimpleStringProperty(nomClient);
            this.nomMateriel = new SimpleStringProperty(nomMateriel);
            this.dateLocation = new SimpleStringProperty(dateLoc);
            this.dateRetourPrevue = new SimpleStringProperty(dateRetour);
            this.dateRetourReelle = new SimpleStringProperty(dateRetourReelle);
            this.statut = new SimpleStringProperty(statut);
        }

        public int getIdLocation() { return idLocation.get(); }
        public String getNomClient() { return nomClient.get(); }
        public String getNomMateriel() { return nomMateriel.get(); }
        public String getDateLocation() { return dateLocation.get(); }
        public String getDateRetourPrevue() { return dateRetourPrevue.get(); }
        public String getDateRetourReelle() { return dateRetourReelle.get(); }
        public String getStatut() { return statut.get(); }
    }
}
