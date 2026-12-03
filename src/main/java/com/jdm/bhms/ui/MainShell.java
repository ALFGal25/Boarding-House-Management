package com.jdm.bhms.ui;

import com.jdm.bhms.model.*;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Window layout after login: sidebar (built from the user's permissions) + content area. */
public class MainShell extends BorderPane {
    private final User user;
    private final StackPane content = new StackPane();
    private final VBox menu = new VBox(6);
    private Button active;
    private Button first;

    public MainShell(User user, Runnable onLogout) {
        this.user = user;

        Label brand = new Label("BHMS");
        brand.getStyleClass().add("brand-title");
        Label sub = new Label("Boarding House Management");
        sub.getStyleClass().add("brand-sub");

        // Administrator and Staff
        nav("\uD83D\uDCCA  Dashboard", Permission.VIEW_AVAILABILITY, DashboardView::new);
        nav("\uD83D\uDC65  Tenants", Permission.MANAGE_TENANTS, TenantsView::new);
        nav("\uD83D\uDECF  Rooms", Permission.MANAGE_ROOMS, RoomsView::new);
        nav("\uD83D\uDD11  Assign Rooms", Permission.ASSIGN_ROOMS, AssignRoomsView::new);
        nav("\uD83D\uDCB5  Payments", Permission.RECORD_PAYMENTS, () -> new PaymentsView(user));
        nav("\uD83D\uDCCC  Reservations", Permission.MANAGE_RESERVATIONS, ReservationsView::new);
        nav("\uD83D\uDCC4  Reports", Permission.GENERATE_REPORTS, ReportsView::new);

        // Tenant
        if (user instanceof TenantAccount tenant) {
            nav("\uD83C\uDFE0  My Rental", Permission.VIEW_OWN_RENTAL, () -> new MyRentalView(tenant));
            nav("\uD83E\uDDFE  Payment History", Permission.VIEW_OWN_PAYMENTS, () -> new PaymentHistoryView(tenant));
            nav("\uD83D\uDCB3  Pay Rent", Permission.PAY_RENT, () -> new PayRentView(tenant));
        }

        Label name = new Label(user.getFullName());
        name.getStyleClass().add("user-name");
        Label role = new Label(user.getRole().label());
        role.getStyleClass().add("user-role");
        Button logout = new Button("Log out");
        logout.getStyleClass().add("logout-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());
        VBox chip = new VBox(3, name, role, new VBox(logout));
        chip.setSpacing(6);
        chip.getStyleClass().add("user-chip");

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox sidebar = new VBox(22, new VBox(2, brand, sub), menu, spacer, chip);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(250);
        sidebar.setAlignment(Pos.TOP_LEFT);

        setLeft(sidebar);
        setCenter(content);
        if (first != null) first.fire();
    }

    private void nav(String label, Permission permission, Supplier<BaseView> screen) {
        if (!user.can(permission)) return;
        Button b = new Button(label);
        b.getStyleClass().add("nav-button");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> {
            if (active != null) active.getStyleClass().remove("nav-button-active");
            b.getStyleClass().add("nav-button-active");
            active = b;
            show(screen.get());
        });
        menu.getChildren().add(b);
        if (first == null) first = b;
    }

    private void show(BaseView view) {
        ScrollPane scroll = new ScrollPane(view);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("page-scroll");
        content.getChildren().setAll(scroll);
    }
}
