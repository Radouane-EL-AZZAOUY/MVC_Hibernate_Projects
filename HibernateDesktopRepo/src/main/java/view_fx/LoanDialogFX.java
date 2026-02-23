package view_fx;

import java.text.SimpleDateFormat;
import java.util.Date;

import controller.ClientController;
import dto.ClientDTO;
import dto.PretDTO;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public class LoanDialogFX extends Dialog<PretDTO> {

    private final ComboBox<String> comboClient = new ComboBox<>();
    private final TextField tfMontant = new TextField();
    private final TextField tfDate = new TextField();

    public LoanDialogFX(Window owner, String title, PretDTO dto, ClientController clientController) {
        setTitle(title);
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        for (ClientDTO c : clientController.getListClients()) {
            comboClient.getItems().add(c.getId() + " - " + c.getNom());
        }
        if (comboClient.getItems().isEmpty() == false) {
            comboClient.getSelectionModel().selectFirst();
        }
        tfDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(16));
        grid.add(new Label("Client"), 0, 0);
        grid.add(comboClient, 1, 0);
        grid.add(new Label("Montant"), 0, 1);
        grid.add(tfMontant, 1, 1);
        grid.add(new Label("Date (yyyy-MM-dd)"), 0, 2);
        grid.add(tfDate, 1, 2);
        comboClient.setPrefWidth(280);
        tfMontant.setPrefWidth(280);
        tfDate.setPrefWidth(280);

        if (dto != null) {
            tfMontant.setText(String.valueOf(dto.getMontant()));
            if (dto.getDatePret() != null)
                tfDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(dto.getDatePret()));
        }

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(400);
        setResultConverter(btn -> btn == ButtonType.OK && validate() ? buildDTO() : null);
    }

    private boolean validate() {
        if (comboClient.getSelectionModel().getSelectedItem() == null) {
            new Alert(Alert.AlertType.ERROR, "Sélectionnez un client.").showAndWait();
            return false;
        }
        try {
            float m = Float.parseFloat(tfMontant.getText().trim());
            if (m <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Montant doit être un nombre > 0.").showAndWait();
            return false;
        }
        try {
            new SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim());
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Date invalide (yyyy-MM-dd).").showAndWait();
            return false;
        }
        return true;
    }

    private PretDTO buildDTO() {
        PretDTO dto = new PretDTO();
        String sel = comboClient.getSelectionModel().getSelectedItem();
        int idClient = Integer.parseInt(sel.split(" - ")[0].trim());
        dto.setIdClient(idClient);
        dto.setMontant(Float.parseFloat(tfMontant.getText().trim()));
        try {
            dto.setDatePret(new SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim()));
        } catch (Exception e) {
            dto.setDatePret(new Date());
        }
        dto.setRembourse(false);
        return dto;
    }
}
