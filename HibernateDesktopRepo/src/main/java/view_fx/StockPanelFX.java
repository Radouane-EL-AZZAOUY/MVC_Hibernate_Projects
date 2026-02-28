package view_fx;

import java.util.List;

import controller.ProduitController;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class StockPanelFX extends BorderPane {

    private final TableView<ProduitDTO> table = new TableView<>();
    private final javafx.collections.ObservableList<ProduitDTO> fullList = javafx.collections.FXCollections.observableArrayList();
    private final javafx.collections.transformation.FilteredList<ProduitDTO> filteredList =
        new javafx.collections.transformation.FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final ProduitController controller = new ProduitController();

    public StockPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher par id, libellé, prix, stock, état…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<ProduitDTO, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(70);
        TableColumn<ProduitDTO, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colLibelle.setPrefWidth(200);
        TableColumn<ProduitDTO, Number> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setPrefWidth(90);
        TableColumn<ProduitDTO, Number> colStock = new TableColumn<>("Qté stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("qtstock"));
        colStock.setPrefWidth(90);
        TableColumn<ProduitDTO, String> colEtat = new TableColumn<>("État");
        colEtat.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
            c.getValue().getQtstock() <= 0 ? "Rupture" : (c.getValue().getQtstock() < 5 ? "Faible" : "OK")));
        colEtat.setPrefWidth(80);
        table.getColumns().setAll(colId, colLibelle, colPrix, colStock, colEtat);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnAdjust = new Button("Ajuster stock");
        btnAdjust.getStyleClass().add("primary");
        btnAdjust.setOnAction(e -> adjustStock());

        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("tool-bar");
        toolbar.getChildren().addAll(
            new Label("Rechercher :"),
            searchField,
            btnRefresh,
            btnAdjust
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
            String etat = dto.getQtstock() <= 0 ? "rupture" : (dto.getQtstock() < 5 ? "faible" : "ok");
            return String.valueOf(dto.getId()).contains(q)
                || (dto.getLibelle() != null && dto.getLibelle().toLowerCase().contains(q))
                || String.valueOf(dto.getPrix()).contains(q)
                || String.valueOf(dto.getQtstock()).contains(q)
                || etat.contains(q);
        });
    }

    private void loadTable() {
        fullList.clear();
        List<ProduitDTO> list = controller.getAllProduitsForManagement();
        if (list != null) fullList.addAll(list);
        applyFilter();
    }

    private void adjustStock() {
        ProduitDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un produit.").showAndWait();
            return;
        }
        try {
            ProduitDTO dto = controller.getProduitDTO(sel.getId());
            StockAdjustDialogFX dlg = new StockAdjustDialogFX(getScene().getWindow(), dto);
            dlg.showAndWait().ifPresent(newQty -> {
                dto.setQtstock(newQty);
                controller.updateProduit(dto, sel.getId());
                new Alert(Alert.AlertType.INFORMATION, "Stock mis à jour.").showAndWait();
                loadTable();
            });
        } catch (ProduitNotFoundException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }
}
