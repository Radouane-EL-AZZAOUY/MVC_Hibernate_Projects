package view_fx;

import java.text.SimpleDateFormat;
import java.util.List;

import controller.PaiementController;
import dto.PaiementDTO;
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

public class PaymentsPanelFX extends BorderPane {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    private final TableView<PaiementDTO> table = new TableView<>();
    private final javafx.collections.ObservableList<PaiementDTO> fullList = javafx.collections.FXCollections.observableArrayList();
    private final javafx.collections.transformation.FilteredList<PaiementDTO> filteredList =
        new javafx.collections.transformation.FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final PaiementController controller = new PaiementController();

    public PaymentsPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher par id, n° commande, montant, date…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<PaiementDTO, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idp"));
        colId.setPrefWidth(70);
        TableColumn<PaiementDTO, Number> colCmd = new TableColumn<>("N° Commande");
        colCmd.setCellValueFactory(new PropertyValueFactory<>("idcmd"));
        colCmd.setPrefWidth(110);
        TableColumn<PaiementDTO, Number> colMontant = new TableColumn<>("Montant");
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colMontant.setPrefWidth(100);
        TableColumn<PaiementDTO, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            c.getValue().getDatePaiement() != null ? SDF.format(c.getValue().getDatePaiement()) : ""));
        colDate.setPrefWidth(120);
        table.getColumns().setAll(colId, colCmd, colMontant, colDate);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnAdd = new Button("Ajouter");
        btnAdd.getStyleClass().add("primary");
        btnAdd.setOnAction(e -> addPayment());
        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("danger");
        btnDelete.setOnAction(e -> deletePayment());

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.getChildren().addAll(
            new Label("Rechercher :"),
            searchField,
            btnRefresh,
            btnAdd,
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
            String dateStr = dto.getDatePaiement() != null ? SDF.format(dto.getDatePaiement()) : "";
            return String.valueOf(dto.getIdp()).contains(q)
                || String.valueOf(dto.getIdcmd()).contains(q)
                || String.format("%.2f", dto.getMontant()).contains(q)
                || dateStr.toLowerCase().contains(q);
        });
    }

    private void loadTable() {
        fullList.clear();
        List<PaiementDTO> list = controller.getAllPaiements();
        if (list != null) fullList.addAll(list);
        applyFilter();
    }

    private void addPayment() {
        PaymentDialogFX dlg = new PaymentDialogFX(getScene().getWindow(), controller);
        dlg.showAndWait().filter(Boolean::booleanValue).ifPresent(v -> loadTable());
    }

    private void deletePayment() {
        PaiementDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un paiement.").showAndWait();
            return;
        }
        if (new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce paiement ?", ButtonType.OK, ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;
        controller.deletePaiement(sel.getIdp());
        new Alert(Alert.AlertType.INFORMATION, "Paiement supprimé.").showAndWait();
        loadTable();
    }
}
