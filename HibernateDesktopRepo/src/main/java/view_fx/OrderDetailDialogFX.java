package view_fx;

import java.text.SimpleDateFormat;
import java.util.List;

import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

public class OrderDetailDialogFX extends Dialog<Void> {

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public OrderDetailDialogFX(Window owner, CommandeDTO cmd) {
        setTitle("Détail commande #" + cmd.getIdcmd());
        if (owner != null) initOwner(owner);
        setHeaderText(null);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        Label dateLbl = new Label("Date: " + (cmd.getDatecmd() != null ? SDF.format(cmd.getDatecmd()) : ""));
        Label clientLbl = new Label("  Client: " + (cmd.getClient() != null ? cmd.getClient().getNom() : ""));
        Label totalLbl = new Label("  Total: " + String.format("%.2f", cmd.getTotal()));
        VBox top = new VBox(4, dateLbl, clientLbl, totalLbl);
        top.setPadding(new Insets(0, 0, 12, 0));

        TableView<Ligne_CommandeDTO> table = new TableView<>();
        TableColumn<Ligne_CommandeDTO, Object> colRef = new TableColumn<>("Réf.");
        colRef.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
            c.getValue().getProduit() != null ? c.getValue().getProduit().getId() : ""));
        TableColumn<Ligne_CommandeDTO, String> colDes = new TableColumn<>("Désignation");
        colDes.setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getProduit() != null ? c.getValue().getProduit().getLibelle() : ""));
        TableColumn<Ligne_CommandeDTO, Number> colQte = new TableColumn<>("Qte");
        colQte.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantite()));
        TableColumn<Ligne_CommandeDTO, Object> colPrix = new TableColumn<>("Prix");
        colPrix.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(
            c.getValue().getProduit() != null ? c.getValue().getProduit().getPrix() : ""));
        TableColumn<Ligne_CommandeDTO, String> colSt = new TableColumn<>("Sous-total");
        colSt.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("%.2f", c.getValue().getSous_total())));
        table.getColumns().setAll(colRef, colDes, colQte, colPrix, colSt);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        List<Ligne_CommandeDTO> lignes = cmd.getLignes();
        if (lignes != null) {
            table.getItems().setAll(lignes);
        }

        BorderPane content = new BorderPane();
        content.setTop(top);
        content.setCenter(table);
        content.setPadding(new Insets(16));
        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(520);
        getDialogPane().setPrefHeight(420);
        setResultConverter(btn -> null);
    }
}
