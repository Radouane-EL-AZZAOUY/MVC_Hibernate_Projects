package view_fx;

import java.util.ArrayList;
import java.util.List;
import controller.ClientController;
import dto.ClientDTO;
import exception.ClientNotFoundException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ClientsPanelFX extends BorderPane {

    private final TableView<ClientDTO> table = new TableView<>();
    private final ObservableList<ClientDTO> fullList = FXCollections.observableArrayList();
    private final FilteredList<ClientDTO> filteredList = new FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final ClientController controller = new ClientController();

    public ClientsPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher par id, nom, capital, adresse…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<ClientDTO, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);
        TableColumn<ClientDTO, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNom.setPrefWidth(200);
        TableColumn<ClientDTO, Number> colCapital = new TableColumn<>("Capital");
        colCapital.setCellValueFactory(new PropertyValueFactory<>("capital"));
        colCapital.setPrefWidth(120);
        TableColumn<ClientDTO, String> colAdresse = new TableColumn<>("Adresse");
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colAdresse.setPrefWidth(300);
        table.getColumns().setAll(colId, colNom, colCapital, colAdresse);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnAdd = new Button("Ajouter");
        btnAdd.getStyleClass().add("primary");
        btnAdd.setOnAction(e -> addClient());
        Button btnEdit = new Button("Modifier");
        btnEdit.setOnAction(e -> editClient());
        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("danger");
        btnDelete.setOnAction(e -> deleteClient());

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.getChildren().addAll(
            new Label("Rechercher :"),
            searchField,
            btnRefresh,
            btnAdd,
            btnEdit,
            btnDelete
        );
        HBox.setHgrow(searchField, Priority.SOMETIMES);

        setTop(toolbar);
        setCenter(table);
        BorderPane.setMargin(toolbar, new Insets(0, 0, 8, 0));

        loadTable();
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        filteredList.setPredicate(dto -> {
            if (q.isEmpty()) return true;
            return String.valueOf(dto.getId()).contains(q)
                || (dto.getNom() != null && dto.getNom().toLowerCase().contains(q))
                || (dto.getAdresse() != null && dto.getAdresse().toLowerCase().contains(q))
                || String.valueOf(dto.getCapital()).contains(q);
        });
    }

    private void loadTable() {
        fullList.clear();
        List<ClientDTO> list = controller.getListClients();
        if (list != null) fullList.addAll(list);
        applyFilter();
    }

    private void addClient() {
        ClientDialogFX dlg = new ClientDialogFX(getScene().getWindow(), "Nouveau client", null);
        dlg.showAndWait().ifPresent(dto -> {
            controller.ajouterClient(dto);
            showInfo("Client ajouté.");
            loadTable();
        });
    }

    private void editClient() {
        ClientDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showWarning("Sélectionnez un client.");
            return;
        }
        int id = sel.getId();
        try {
            ClientDTO dto = controller.getClientDTO(id);
            ClientDialogFX dlg = new ClientDialogFX(getScene().getWindow(), "Modifier client", dto);
            dlg.showAndWait().ifPresent(updated -> {
                controller.modifierClient(updated, id);
                showInfo("Client modifié.");
                loadTable();
            });
        } catch (ClientNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void deleteClient() {
        ClientDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showWarning("Sélectionnez un client.");
            return;
        }
        if (showConfirm("Supprimer ce client ?") != ButtonType.OK) return;
        boolean ok = controller.supprimerClient(sel.getId());
        if (ok) {
            showInfo("Client supprimé.");
            loadTable();
        } else {
            showError("Impossible de supprimer (client a des commandes).");
        }
    }

    private void showInfo(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg).showAndWait();
    }
    private void showWarning(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }
    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }
    private ButtonType showConfirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL);
        return a.showAndWait().orElse(ButtonType.CANCEL);
    }
}
