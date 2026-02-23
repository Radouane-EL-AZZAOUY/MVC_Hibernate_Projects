package view_fx;

import dto.ProduitDTO;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public class StockAdjustDialogFX extends Dialog<Integer> {

    private final TextField tfQty = new TextField();

    public StockAdjustDialogFX(Window owner, ProduitDTO dto) {
        setTitle("Ajuster stock - " + dto.getLibelle());
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(16));
        grid.add(new Label("Qté actuelle"), 0, 0);
        grid.add(new Label(String.valueOf(dto.getQtstock())), 1, 0);
        grid.add(new Label("Nouvelle qté"), 0, 1);
        tfQty.setText(String.valueOf(dto.getQtstock()));
        tfQty.setPrefWidth(120);
        grid.add(tfQty, 1, 1);

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(320);
        setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                int q = Integer.parseInt(tfQty.getText().trim());
                if (q < 0) throw new NumberFormatException();
                return q;
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.ERROR, "Entrez un entier >= 0.").showAndWait();
                return null;
            }
        });
    }
}
