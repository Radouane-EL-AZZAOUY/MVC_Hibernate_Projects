package view_fx;

import java.text.SimpleDateFormat;
import java.util.List;

import controller.ClientController;
import controller.PretController;
import dto.PretDTO;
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

public class LoansPanelFX extends BorderPane {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    private final TableView<LoanRow> table = new TableView<>();
    private final javafx.collections.ObservableList<LoanRow> fullList = javafx.collections.FXCollections.observableArrayList();
    private final javafx.collections.transformation.FilteredList<LoanRow> filteredList =
        new javafx.collections.transformation.FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final PretController controller = new PretController();
    private final ClientController clientController = new ClientController();

    public LoansPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<LoanRow, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("idpret"));
        colId.setPrefWidth(70);
        TableColumn<LoanRow, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colClient.setPrefWidth(180);
        TableColumn<LoanRow, Number> colMontant = new TableColumn<>("Montant");
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colMontant.setPrefWidth(100);
        TableColumn<LoanRow, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateStr"));
        colDate.setPrefWidth(120);
        TableColumn<LoanRow, String> colRemb = new TableColumn<>("Remboursé");
        colRemb.setCellValueFactory(new PropertyValueFactory<>("rembourseStr"));
        colRemb.setPrefWidth(90);
        table.getColumns().setAll(colId, colClient, colMontant, colDate, colRemb);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnAdd = new Button("Ajouter");
        btnAdd.getStyleClass().add("primary");
        btnAdd.setOnAction(e -> addLoan());
        Button btnMark = new Button("Marquer remboursé");
        btnMark.setOnAction(e -> markRepaid());
        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("danger");
        btnDelete.setOnAction(e -> deleteLoan());

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.getChildren().addAll(
            new Label("Rechercher :"),
            searchField,
            btnRefresh,
            btnAdd,
            btnMark,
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
        filteredList.setPredicate(row -> {
            if (q.isEmpty()) return true;
            return String.valueOf(row.getIdpret()).contains(q)
                || (row.getClientName() != null && row.getClientName().toLowerCase().contains(q))
                || String.valueOf(row.getMontant()).contains(q)
                || (row.getDateStr() != null && row.getDateStr().toLowerCase().contains(q))
                || (row.getRembourseStr() != null && row.getRembourseStr().toLowerCase().contains(q));
        });
    }

    private void loadTable() {
        fullList.clear();
        List<PretDTO> list = controller.getAllPrets();
        if (list != null) {
            for (PretDTO dto : list) {
                String clientName = "";
                try {
                    clientName = clientController.getClientDTO(dto.getIdClient()).getNom();
                } catch (Exception ignored) {}
                String dateStr = dto.getDatePret() != null ? SDF.format(dto.getDatePret()) : "";
                String remb = dto.isRembourse() ? "Oui" : "Non";
                fullList.add(new LoanRow(dto.getIdpret(), clientName, dto.getMontant(), dateStr, remb));
            }
        }
        applyFilter();
    }

    private void addLoan() {
        LoanDialogFX dlg = new LoanDialogFX(getScene().getWindow(), "Nouveau prêt", null, clientController);
        dlg.showAndWait().ifPresent(dto -> {
            try {
                controller.addPret(dto);
                new Alert(Alert.AlertType.INFORMATION, "Prêt enregistré.").showAndWait();
                loadTable();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });
    }

    private void markRepaid() {
        LoanRow sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un prêt.").showAndWait();
            return;
        }
        PretDTO dto = controller.getPretById(sel.getIdpret());
        if (dto == null) return;
        dto.setRembourse(true);
        controller.updatePret(dto, sel.getIdpret());
        new Alert(Alert.AlertType.INFORMATION, "Prêt marqué remboursé.").showAndWait();
        loadTable();
    }

    private void deleteLoan() {
        LoanRow sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un prêt.").showAndWait();
            return;
        }
        if (new Alert(Alert.AlertType.CONFIRMATION, "Supprimer ce prêt ?", ButtonType.OK, ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;
        controller.deletePret(sel.getIdpret());
        new Alert(Alert.AlertType.INFORMATION, "Prêt supprimé.").showAndWait();
        loadTable();
    }
}
