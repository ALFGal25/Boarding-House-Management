package com.jdm.bhms;

import com.jdm.bhms.db.Database;
import com.jdm.bhms.model.User;
import com.jdm.bhms.ui.CustomerPortalView;
import com.jdm.bhms.ui.LoginView;
import com.jdm.bhms.ui.MainShell;
import com.jdm.bhms.ui.Ui;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {
    private final StackPane root = new StackPane();

    @Override
    public void start(Stage stage) {
        // Safety net: any unexpected error is shown instead of silently failing.
        Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            Ui.error(e.getMessage() != null ? e.getMessage() : e.toString());
        });

        Scene scene = new Scene(root, 1240, 780);
        scene.getStylesheets().add(Ui.CSS);
        stage.setScene(scene);
        stage.setTitle("Boarding House Management System");
        stage.setMinWidth(1040);
        stage.setMinHeight(680);

        try {
            Database.init();
        } catch (RuntimeException e) {
            Ui.error("Could not connect to the database.\n\nMake sure MySQL is running and db.properties has the right " +
                    "url, user and password.\n\nDetails: " + e.getMessage());
            Platform.exit();
            return;
        }
        showLogin();
        stage.show();
    }

    private void showLogin() {
        root.getChildren().setAll(new LoginView(this::showMain, this::showCustomer));
    }

    private void showMain(User user) {
        root.getChildren().setAll(new MainShell(user, this::showLogin));
    }

    private void showCustomer() {
        root.getChildren().setAll(new CustomerPortalView(this::showLogin));
    }
}
