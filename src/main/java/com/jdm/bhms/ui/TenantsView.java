package com.jdm.bhms.ui;

import com.jdm.bhms.dao.TenantDAO;
import com.jdm.bhms.model.Tenant;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Feature 2: Manage tenant records (Administrator). */
public class TenantsView extends BaseView {
    private final TenantDAO dao = new TenantDAO();
    private final TableView<Tenant> table = Ui.table();
    private final TextField search = new TextField();

    public TenantsView() {
        super("Tenant Records", "Add, update and remove tenant information");

        Button add = Ui.primary("+ Add Tenant");
        add.setOnAction(Ui.safe(() -> openForm(null)));
        addActions(add);

        search.setPromptText("Search by name, contact number or username");
        search.setPrefWidth(360);
        Button edit = Ui.secondary("Edit");
        edit.setOnAction(Ui.safe(() -> openForm(selected())));
        Button delete = Ui.danger("Delete");
        delete.setOnAction(Ui.safe(this::delete));

        Ui.addColumns(table,
                Ui.col("Full name", 180, Tenant::getFullName),
                Ui.col("Contact", 120, Tenant::getContactNumber),
                Ui.col("Address", 200, Tenant::getAddress),
                Ui.col("Emergency contact", 190, Tenant::getEmergencyContact),
                Ui.col("Username", 110, t -> t.getUsername() == null ? "" : t.getUsername()),
                Ui.col("Room", 70, t -> t.getRoomNumber() == null ? "-" : t.getRoomNumber()));
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && table.getSelectionModel().getSelectedItem() != null) {
                openForm(table.getSelectionModel().getSelectedItem());
            }
        });

        HBox bar = Ui.row(10, search, Ui.spacer(), edit, delete);
        getChildren().add(Ui.grow(Ui.card(bar, table)));
        search.textProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(dao.findAll(search.getText()));
    }

    private Tenant selected() {
        Tenant t = table.getSelectionModel().getSelectedItem();
        if (t == null) throw new IllegalArgumentException("Please select a tenant in the table first.");
        return t;
    }

    private void openForm(Tenant existing) {
        boolean isNew = existing == null;
        TextField name = new TextField(isNew ? "" : existing.getFullName());
        TextField contact = new TextField(isNew ? "" : existing.getContactNumber());
        TextField address = new TextField(isNew ? "" : existing.getAddress());
        TextField emergency = new TextField(isNew ? "" : existing.getEmergencyContact());
        emergency.setPromptText("Name and number, e.g. Maria Cruz - 0917 123 4567");
        TextField username = new TextField(isNew ? "" : existing.getUsername());
        username.setDisable(!isNew);
        PasswordField password = new PasswordField();
        password.setPromptText(isNew ? "At least 6 characters" : "Leave blank to keep the current password");

        VBox form = new VBox(12,
                Ui.field("Full name", name), Ui.field("Contact number", contact),
                Ui.field("Address", address), Ui.field("Emergency contact", emergency),
                new Separator(),
                Ui.field("Login username", username), Ui.field("Password", password));
        form.setPrefWidth(430);

        boolean saved = Ui.form(isNew ? "Add Tenant" : "Edit Tenant", "Save", form, () -> {
            Tenant t = new Tenant();
            if (!isNew) t.setId(existing.getId());
            t.setFullName(Ui.required(name, "Full name"));
            t.setContactNumber(Ui.required(contact, "Contact number"));
            if (!t.getContactNumber().matches("[0-9+\\-() ]{7,20}")) {
                throw new IllegalArgumentException("Contact number should contain only digits, spaces, + - ( ).");
            }
            t.setAddress(Ui.required(address, "Address"));
            t.setEmergencyContact(Ui.required(emergency, "Emergency contact"));

            String pw = password.getText();
            if (isNew) {
                String user = Ui.required(username, "Username");
                if (!user.matches("[A-Za-z0-9_.]{3,30}")) {
                    throw new IllegalArgumentException("Username must be 3-30 letters, numbers, dots or underscores.");
                }
                if (pw.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
                dao.save(t, user, pw);
            } else {
                if (!pw.isBlank() && pw.length() < 6) {
                    throw new IllegalArgumentException("Password must be at least 6 characters.");
                }
                dao.save(t, existing.getUsername(), pw);
            }
        });
        if (saved) refresh();
    }

    private void delete() {
        Tenant t = selected();
        if (Ui.confirm("Delete " + t.getFullName() + " and all of their payment records?\nThis cannot be undone.")) {
            dao.delete(t.getId());
            refresh();
        }
    }
}
