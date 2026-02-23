package view_fx;

import java.text.SimpleDateFormat;
import java.util.Date;

import controller.CommandeController;
import controller.PaiementController;
import dto.PaiementDTO;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Window;

public class PaymentDialogFX extends Dialog<Boolean> {

    private final TextField tfIdCmd = new TextField();
    private final TextField tfMontant = new TextField();
    private final TextField tfDate = new TextField();

    public PaymentDialogFX(Window owner, PaiementController paiementController) {
        setTitle("Nouveau paiement");
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        tfDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(16));
        grid.add(new Label("N° Commande"), 0, 0);
        grid.add(tfIdCmd, 1, 0);
        grid.add(new Label("Montant"), 0, 1);
        grid.add(tfMontant, 1, 1);
        grid.add(new Label("Date (yyyy-MM-dd)"), 0, 2);
        grid.add(tfDate, 1, 2);
        tfIdCmd.setPrefWidth(200);
        tfMontant.setPrefWidth(200);
        tfDate.setPrefWidth(200);

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(380);
        setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            return validateAndSave(paiementController) ? Boolean.TRUE : null;
        });
    }

    private boolean validateAndSave(PaiementController controller) {
        int idcmd;
        float montant;
        try {
            idcmd = Integer.parseInt(tfIdCmd.getText().trim());
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "N° commande invalide.").showAndWait();
            return false;
        }
        try {
            montant = Float.parseFloat(tfMontant.getText().trim());
            if (montant <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "Montant doit être un nombre > 0.").showAndWait();
            return false;
        }
        Date date;
        try {
            date = new SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim());
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Date invalide (yyyy-MM-dd).").showAndWait();
            return false;
        }
        if (new CommandeController().getCommandeDTOById(idcmd) == null) {
            new Alert(Alert.AlertType.ERROR, "Commande introuvable.").showAndWait();
            return false;
        }
        PaiementDTO dto = new PaiementDTO();
        dto.setIdcmd(idcmd);
        dto.setMontant(montant);
        dto.setDatePaiement(date);
        try {
            controller.addPaiement(dto);
            new Alert(Alert.AlertType.INFORMATION, "Paiement enregistré.").showAndWait();
            return true;
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            return false;
        }
    }
}
