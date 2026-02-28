package view_fx;

import dto.ProduitDTO;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public class ProductDialogFX extends Dialog<ProduitDTO> {

    private final TextField tfLibelle = new TextField();
    private final TextField tfPrix = new TextField();
    private final TextField tfQtstock = new TextField();

    public ProductDialogFX(Window owner, String title, ProduitDTO dto) {
        setTitle(title);
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(16));
        grid.add(new Label("Libellé"), 0, 0);
        grid.add(tfLibelle, 1, 0);
        grid.add(new Label("Prix"), 0, 1);
        grid.add(tfPrix, 1, 1);
        grid.add(new Label("Qté stock"), 0, 2);
        grid.add(tfQtstock, 1, 2);
        tfLibelle.setPrefWidth(280);
        tfPrix.setPrefWidth(280);
        tfQtstock.setPrefWidth(280);

        if (dto != null) {
            tfLibelle.setText(dto.getLibelle());
            tfPrix.setText(String.valueOf(dto.getPrix()));
            tfQtstock.setText(String.valueOf(dto.getQtstock()));
        } else {
            tfQtstock.setText("0");
        }

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(400);
        setResultConverter(btn -> btn == ButtonType.OK && validate() ? buildDTO() : null);
    }

    private boolean validate() {
        if (tfLibelle.getText() == null || tfLibelle.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Libellé obligatoire.").showAndWait();
            return false;
        }
        try {
            Float.parseFloat(tfPrix.getText().trim());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Prix doit être un nombre.").showAndWait();
            return false;
        }
        try {
            int q = Integer.parseInt(tfQtstock.getText().trim());
            if (q < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Qté stock doit être un entier >= 0.").showAndWait();
            return false;
        }
        return true;
    }

    private ProduitDTO buildDTO() {
        ProduitDTO dto = new ProduitDTO();
        dto.setLibelle(tfLibelle.getText().trim());
        dto.setPrix(Float.parseFloat(tfPrix.getText().trim()));
        dto.setQtstock(Integer.parseInt(tfQtstock.getText().trim()));
        return dto;
    }
}
