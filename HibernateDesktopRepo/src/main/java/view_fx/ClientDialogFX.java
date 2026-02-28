package view_fx;

import dto.ClientDTO;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public class ClientDialogFX extends Dialog<ClientDTO> {

    private final TextField tfNom = new TextField();
    private final TextField tfCapital = new TextField();
    private final TextField tfAdresse = new TextField();

    public ClientDialogFX(Window owner, String title, ClientDTO dto) {
        setTitle(title);
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Nom"), 0, 0);
        grid.add(tfNom, 1, 0);
        grid.add(new Label("Capital"), 0, 1);
        grid.add(tfCapital, 1, 1);
        grid.add(new Label("Adresse"), 0, 2);
        grid.add(tfAdresse, 1, 2);
        tfNom.setPrefWidth(280);
        tfCapital.setPrefWidth(280);
        tfAdresse.setPrefWidth(280);

        if (dto != null) {
            tfNom.setText(dto.getNom());
            tfCapital.setText(String.valueOf(dto.getCapital()));
            tfAdresse.setText(dto.getAdresse() != null ? dto.getAdresse() : "");
        }

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(400);
        setResultConverter(btn -> btn == ButtonType.OK && validate() ? buildDTO() : null);
    }

    private boolean validate() {
        if (tfNom.getText() == null || tfNom.getText().trim().isEmpty()) {
            new Alert(Alert.AlertType.ERROR, "Nom obligatoire.").showAndWait();
            return false;
        }
        try {
            Double.parseDouble(tfCapital.getText().trim());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Capital doit être un nombre.").showAndWait();
            return false;
        }
        return true;
    }

    private ClientDTO buildDTO() {
        ClientDTO dto = new ClientDTO();
        dto.setNom(tfNom.getText().trim());
        dto.setCapital(Double.parseDouble(tfCapital.getText().trim()));
        dto.setAdresse(tfAdresse.getText() != null ? tfAdresse.getText().trim() : "");
        return dto;
    }
}
