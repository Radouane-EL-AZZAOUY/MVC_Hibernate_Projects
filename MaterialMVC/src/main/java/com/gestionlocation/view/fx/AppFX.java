package com.gestionlocation.view.fx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX application: modern UI for Gestion Location Matériel Informatique.
 */
public class AppFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("tab-pane");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        ClientViewFX clientView = new ClientViewFX();
        MaterielViewFX materielView = new MaterielViewFX();
        LocationViewFX locationView = new LocationViewFX();

        tabPane.getTabs().addAll(
            new Tab("Clients", clientView.getView()),
            new Tab("Matériel", materielView.getView()),
            new Tab("Locations", locationView.getView())
        );

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab.getContent() == clientView.getView()) clientView.refresh();
            else if (newTab.getContent() == materielView.getView()) materielView.refresh();
            else if (newTab.getContent() == locationView.getView()) locationView.refresh();
        });

        BorderPane root = new BorderPane(tabPane);
        root.setPadding(Insets.EMPTY);

        Scene scene = new Scene(root, 1000, 640);
        String css = getClass().getResource("/app.css") != null
            ? getClass().getResource("/app.css").toExternalForm()
            : null;
        if (css != null) {
            scene.getStylesheets().add(css);
        }

        primaryStage.setTitle("Gestion Location Matériel Informatique");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(560);
        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
