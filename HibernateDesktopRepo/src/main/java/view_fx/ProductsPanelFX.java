package view_fx;

import java.util.List;

import controller.ProduitController;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;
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

public class ProductsPanelFX extends BorderPane {

    private final TableView<ProduitDTO> table = new TableView<>();
    private final javafx.collections.ObservableList<ProduitDTO> fullList = javafx.collections.FXCollections.observableArrayList();
    private final javafx.collections.transformation.FilteredList<ProduitDTO> filteredList =
        new javafx.collections.transformation.FilteredList<>(fullList, e -> true);
    private final TextField searchField = new TextField();
    private final ProduitController controller = new ProduitController();

    public ProductsPanelFX() {
        searchField.getStyleClass().add("search-field");
        searchField.setPromptText("Rechercher par id, libellé, prix, stock…");
        searchField.textProperty().addListener((o, a, b) -> applyFilter());

        TableColumn<ProduitDTO, Number> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(80);
        TableColumn<ProduitDTO, String> colLibelle = new TableColumn<>("Libellé");
        colLibelle.setCellValueFactory(new PropertyValueFactory<>("libelle"));
        colLibelle.setPrefWidth(220);
        TableColumn<ProduitDTO, Number> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colPrix.setPrefWidth(100);
        TableColumn<ProduitDTO, Number> colStock = new TableColumn<>("Qté stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("qtstock"));
        colStock.setPrefWidth(100);
        table.getColumns().setAll(colId, colLibelle, colPrix, colStock);
        table.setItems(filteredList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.setOnAction(e -> loadTable());
        Button btnAdd = new Button("Ajouter");
        btnAdd.getStyleClass().add("primary");
        btnAdd.setOnAction(e -> addProduct());
        Button btnEdit = new Button("Modifier");
        btnEdit.setOnAction(e -> editProduct());
        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("danger");
        btnDelete.setOnAction(e -> deleteProduct());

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
                || (dto.getLibelle() != null && dto.getLibelle().toLowerCase().contains(q))
                || String.valueOf(dto.getPrix()).contains(q)
                || String.valueOf(dto.getQtstock()).contains(q);
        });
    }

    private void loadTable() {
        fullList.clear();
        List<ProduitDTO> list = controller.getAllProduitsForManagement();
        if (list != null) fullList.addAll(list);
        applyFilter();
    }

    private void addProduct() {
        ProductDialogFX dlg = new ProductDialogFX(getScene().getWindow(), "Nouveau produit", null);
        dlg.showAndWait().ifPresent(dto -> {
            controller.createProduit(dto);
            showInfo("Produit ajouté.");
            loadTable();
        });
    }

    private void editProduct() {
        ProduitDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showWarning("Sélectionnez un produit.");
            return;
        }
        try {
            ProduitDTO dto = controller.getProduitDTO(sel.getId());
            ProductDialogFX dlg = new ProductDialogFX(getScene().getWindow(), "Modifier produit", dto);
            dlg.showAndWait().ifPresent(updated -> {
                controller.updateProduit(updated, sel.getId());
                showInfo("Produit modifié.");
                loadTable();
            });
        } catch (ProduitNotFoundException e) {
            showError(e.getMessage());
        }
    }

    private void deleteProduct() {
        ProduitDTO sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showWarning("Sélectionnez un produit.");
            return;
        }
        if (showConfirm("Supprimer ce produit ?") != ButtonType.OK) return;
        boolean ok = controller.deleteProduit(sel.getId());
        if (ok) {
            showInfo("Produit supprimé.");
            loadTable();
        } else {
            showError("Impossible de supprimer (produit utilisé dans des commandes).");
        }
    }

    private void showInfo(String msg) { new Alert(Alert.AlertType.INFORMATION, msg).showAndWait(); }
    private void showWarning(String msg) { new Alert(Alert.AlertType.WARNING, msg).showAndWait(); }
    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg).showAndWait(); }
    private ButtonType showConfirm(String msg) {
        return new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.OK, ButtonType.CANCEL).showAndWait().orElse(ButtonType.CANCEL);
    }
}
