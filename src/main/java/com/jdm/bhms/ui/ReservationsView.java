package com.jdm.bhms.ui;

import com.jdm.bhms.dao.ReservationDAO;
import com.jdm.bhms.model.Reservation;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

import java.time.format.DateTimeFormatter;

/** Staff side of "Reserve a room": review what customers requested. */
public class ReservationsView extends BaseView {
    private final ReservationDAO dao = new ReservationDAO();
    private final TableView<Reservation> table = Ui.table();

    public ReservationsView() {
        super("Reservations", "Room reservations requested by customers");

        Ui.addColumns(table,
                Ui.col("Customer", 190, Reservation::getCustomerName),
                Ui.col("Contact", 130, Reservation::getContactNumber),
                Ui.col("Room", 70, Reservation::getRoomNumber),
                Ui.col("Move-in", 100, r -> r.getMoveInDate().toString()),
                Ui.col("Requested", 150, r -> r.getCreatedAt() == null ? "" :
                        r.getCreatedAt().format(DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a"))),
                Ui.badgeCol("Status", 110, r -> Ui.title(r.getStatus())));

        Button confirm = Ui.primary("Confirm");
        confirm.setOnAction(Ui.safe(() -> change("CONFIRMED")));
        Button complete = Ui.secondary("Mark completed");
        complete.setOnAction(Ui.safe(() -> change("COMPLETED")));
        Button cancel = Ui.danger("Cancel");
        cancel.setOnAction(Ui.safe(() -> change("CANCELLED")));

        Label hint = new Label("Pending and confirmed reservations hold a bed. Mark completed once the customer has moved in.");
        hint.getStyleClass().add("muted");
        HBox bar = Ui.row(10, hint, Ui.spacer(), confirm, complete, cancel);
        getChildren().add(Ui.grow(Ui.card(bar, table)));
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(dao.findAll());
    }

    private void change(String status) {
        Reservation r = table.getSelectionModel().getSelectedItem();
        if (r == null) throw new IllegalArgumentException("Please select a reservation first.");
        dao.updateStatus(r.getId(), status);
        refresh();
    }
}
