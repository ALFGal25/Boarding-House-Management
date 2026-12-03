package com.jdm.bhms.ui;

import com.jdm.bhms.dao.UserDAO;
import com.jdm.bhms.db.DataAccessException;
import com.jdm.bhms.model.User;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginView extends HBox {

    public LoginView(Consumer<User> onLogin, Runnable onBrowseRooms) {
        UserDAO users = new UserDAO();

        // ----- left brand panel -----
        Label heading = new Label("Boarding House\nManagement System");
        heading.getStyleClass().add("login-heading");
        Label tagline = new Label("Rooms, tenants and rent payments, all in one organized place.");
        tagline.getStyleClass().add("login-tagline");
        tagline.setWrapText(true);
        VBox features = new VBox(12, feature("\u2714  Manage tenant records and room assignments"),
                feature("\u2714  Record and monitor rental payments"),
                feature("\u2714  Generate payment reports in seconds"));
        VBox left = new VBox(26, heading, tagline, features);
        left.getStyleClass().add("login-left");
        left.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(left, Priority.ALWAYS);

        // ----- right form panel -----
        Label title = new Label("Welcome back");
        title.getStyleClass().add("login-title");
        Label sub = new Label("Sign in as administrator, staff or tenant.");
        sub.getStyleClass().add("muted");

        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        Label error = new Label();
        error.getStyleClass().add("error-label");
        error.setWrapText(true);

        Button signIn = Ui.primary("Sign in");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setDefaultButton(true);

        Runnable attempt = () -> {
            String u = username.getText().trim();
            String p = password.getText();
            if (u.isEmpty() || p.isEmpty()) {
                error.setText("Enter your username and password.");
                return;
            }
            try {
                users.authenticate(u, p).ifPresentOrElse(onLogin,
                        () -> error.setText("Invalid username or password."));
            } catch (DataAccessException ex) {
                error.setText(ex.getMessage());
            }
        };
        signIn.setOnAction(e -> attempt.run());
        password.setOnAction(e -> attempt.run());

        Label or = new Label("Looking for a room?");
        or.getStyleClass().add("divider-label");
        Button browse = Ui.secondary("Browse available rooms");
        browse.setMaxWidth(Double.MAX_VALUE);
        browse.setOnAction(e -> onBrowseRooms.run());

        VBox form = new VBox(14, title, sub, Ui.field("Username", username), Ui.field("Password", password),
                error, signIn, new VBox(8, or, browse));
        form.setMaxWidth(340);
        form.setAlignment(Pos.CENTER_LEFT);

        VBox right = new VBox(form);
        right.getStyleClass().add("login-right");
        right.setAlignment(Pos.CENTER);
        right.setMinWidth(470);
        right.setPrefWidth(470);

        getChildren().addAll(left, right);
    }

    private Label feature(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("login-feature");
        return l;
    }
}
