package com.jdm.bhms.ui;

import com.jdm.bhms.dao.RoomDAO;
import com.jdm.bhms.model.Room;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/** Features 4 and 8: manage room information and see availability (Administrator, Staff). */
public class RoomsView extends BaseView {
    private final RoomDAO dao = new RoomDAO();
    private final TableView<Room> table = Ui.table();

    public RoomsView() {
        super("Rooms", "Room information and availability");

        Button add = Ui.primary("+ Add Room");
        add.setOnAction(Ui.safe(() -> openForm(null)));
        addActions(add);

        Button edit = Ui.secondary("Edit");
        edit.setOnAction(Ui.safe(() -> openForm(selected())));
        Button delete = Ui.danger("Delete");
        delete.setOnAction(Ui.safe(this::delete));

        Ui.addColumns(table,
                Ui.col("Room", 70, Room::getRoomNumber),
                Ui.col("Type", 110, Room::getRoomType),
                Ui.col("Rate / month", 120, r -> Ui.peso(r.getMonthlyRate())),
                Ui.col("Capacity", 80, r -> String.valueOf(r.getCapacity())),
                Ui.col("Occupied", 80, r -> String.valueOf(r.getOccupants())),
                Ui.col("Reserved", 80, r -> String.valueOf(r.getReserved())),
                Ui.col("Free beds", 80, r -> String.valueOf(r.getAvailableSlots())),
                Ui.badgeCol("Status", 130, Room::getStatus),
                Ui.col("Description", 220, Room::getDescription));
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && table.getSelectionModel().getSelectedItem() != null) {
                openForm(table.getSelectionModel().getSelectedItem());
            }
        });

        Label hint = new Label("Rate is per tenant (per bed). Changing a rate does not change existing rental records.");
        hint.getStyleClass().add("muted");
        HBox bar = Ui.row(10, hint, Ui.spacer(), edit, delete);
        getChildren().add(Ui.grow(Ui.card(bar, table)));
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(dao.findAll());
    }

    private Room selected() {
        Room r = table.getSelectionModel().getSelectedItem();
        if (r == null) throw new IllegalArgumentException("Please select a room in the table first.");
        return r;
    }

    private void openForm(Room existing) {
        boolean isNew = existing == null;
        TextField number = new TextField(isNew ? "" : existing.getRoomNumber());
        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Single", "Double", "Triple", "Quad", "Bed Spacer");
        type.setValue(isNew ? "Double" : existing.getRoomType());
        Spinner<Integer> capacity = new Spinner<>(1, 20, isNew ? 2 : existing.getCapacity());
        capacity.setEditable(true);
        capacity.setMaxWidth(Double.MAX_VALUE);
        TextField rate = new TextField(isNew ? "" : existing.getMonthlyRate().toPlainString());
        rate.setPromptText("e.g. 2500");
        TextField description = new TextField(isNew ? "" : existing.getDescription());

        VBox form = new VBox(12, Ui.field("Room number", number), Ui.field("Room type", type),
                Ui.field("Capacity (beds)", capacity), Ui.field("Monthly rate per tenant (PHP)", rate),
                Ui.field("Description", description));
        form.setPrefWidth(400);

        boolean saved = Ui.form(isNew ? "Add Room" : "Edit Room", "Save", form, () -> {
            Room r = new Room();
            if (!isNew) r.setId(existing.getId());
            r.setRoomNumber(Ui.required(number, "Room number"));
            r.setRoomType(type.getValue());
            capacity.commitValue();
            int cap = capacity.getValue();
            if (!isNew && cap < existing.getOccupants()) {
                throw new IllegalArgumentException("Capacity cannot be lower than the current number of occupants ("
                        + existing.getOccupants() + ").");
            }
            r.setCapacity(cap);
            r.setMonthlyRate(Ui.parseMoney(rate.getText()));
            r.setDescription(description.getText().trim());
            dao.save(r);
        });
        if (saved) refresh();
    }

    private void delete() {
        Room r = selected();
        if (r.getOccupants() > 0) {
            throw new IllegalArgumentException("Room " + r.getRoomNumber() + " still has tenants.");
        }
        if (Ui.confirm("Delete Room " + r.getRoomNumber() + "?")) {
            dao.delete(r.getId());
            refresh();
        }
    }
}
