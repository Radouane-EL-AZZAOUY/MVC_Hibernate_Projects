package view_fx;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX entry point – modern UI for Gestion Commerciale.
 */
public class AppFX extends Application {

    @Override
    public void start(Stage primaryStage) {
        TabPane tabPane = new TabPane();
        tabPane.getStyleClass().add("tab-pane");
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().addAll(
            new Tab("Clients", new ClientsPanelFX()),
            new Tab("Produits", new ProductsPanelFX()),
            new Tab("Commandes", new OrdersPanelFX()),
            new Tab("Stock", new StockPanelFX()),
            new Tab("Paiements", new PaymentsPanelFX()),
            new Tab("Prêts", new LoansPanelFX())
        );

        BorderPane root = new BorderPane(tabPane);
        root.setPadding(new Insets(0));

        Scene scene = new Scene(root, 1000, 620);
        String css = getClass().getResource("/app.css") != null
            ? getClass().getResource("/app.css").toExternalForm()
            : null;
        if (css != null) {
            scene.getStylesheets().add(css);
        }

        primaryStage.setTitle("Gestion Commerciale");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(500);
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
