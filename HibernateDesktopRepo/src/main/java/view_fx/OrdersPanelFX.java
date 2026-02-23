package view_fx;

import java.text.SimpleDateFormat;
import java.util.List;

import controller.CommandeController;
import dto.CommandeDTO;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javax.swing.SwingUtilities;

public class OrdersPanelFX extends BorderPane {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    private final TableView<CommandeDTO> table = new TableView<>();
    private final javafx.collections.ObservableList<CommandeDTO> fullList = javafx.collections.FXCollections.observableArrayList();
    private final javafx.collections.transformation.FilteredList<CommandeDTO> filteredList =
        new javafx.collections.transformation.FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final CommandeController controller = new CommandeController();

    public OrdersPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher par n° commande, date, client, total…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<CommandeDTO, Number> colId = new TableColumn<>("N° Cde");
        colId.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getIdcmd()));
        colId.setPrefWidth(90);
        TableColumn<CommandeDTO, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getDatecmd() != null ? SDF.format(c.getValue().getDatecmd()) : ""));
        colDate.setPrefWidth(120);
        TableColumn<CommandeDTO, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getClient() != null ? c.getValue().getClient().getNom() : ""));
        colClient.setPrefWidth(200);
        TableColumn<CommandeDTO, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("%.2f", c.getValue().getTotal())));
        colTotal.setPrefWidth(100);
        table.getColumns().setAll(colId, colDate, colClient, colTotal);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnView = new Button("Voir détail");
        btnView.setOnAction(e -> viewOrderDetail());
        Button btnNewOrder = new Button("Nouvelle commande");
        btnNewOrder.getStyleClass().add("primary");
        btnNewOrder.setOnAction(e -> openNewOrderForm());

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.getChildren().addAll(
            new Label("Rechercher :"),
            searchField,
            btnRefresh,
            btnView,
            btnNewOrder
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
            String dateStr = dto.getDatecmd() != null ? SDF.format(dto.getDatecmd()) : "";
            String clientName = dto.getClient() != null ? dto.getClient().getNom() : "";
            return String.valueOf(dto.getIdcmd()).contains(q)
                || dateStr.toLowerCase().contains(q)
                || (clientName != null && clientName.toLowerCase().contains(q))
                || String.format("%.2f", dto.getTotal()).contains(q);
        });
    }

    private void loadTable() {
        fullList.clear();
        List<CommandeDTO> list = controller.getAllCommandes();
        if (list != null) fullList.addAll(list);
        applyFilter();
    }

    private void viewOrderDetail() {
        CommandeDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez une commande.").showAndWait();
            return;
        }
        CommandeDTO cmd = controller.getCommandeDTOById(sel.getIdcmd());
        if (cmd == null) return;
        OrderDetailDialogFX dlg = new OrderDetailDialogFX(getScene().getWindow(), cmd);
        dlg.showAndWait();
    }

    private void openNewOrderForm() {
        SwingUtilities.invokeLater(() -> {
            view.Form_Commande form = new view.Form_Commande();
            form.setVisible(true);
        });
        loadTable();
    }
}
