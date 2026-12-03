package com.jdm.bhms.ui;

import com.jdm.bhms.dao.AssignmentDAO;
import com.jdm.bhms.dao.RoomDAO;
import com.jdm.bhms.dao.TenantDAO;
import com.jdm.bhms.model.Assignment;
import com.jdm.bhms.model.Room;
import com.jdm.bhms.model.Tenant;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/** Feature 6: Assign tenants to available rooms (Administrator, Staff). */
public class AssignRoomsView extends BaseView {
    private final TenantDAO tenantDao = new TenantDAO();
    private final RoomDAO roomDao = new RoomDAO();
    private final AssignmentDAO dao = new AssignmentDAO();

    private final ComboBox<Tenant> tenantBox = Ui.combo(t -> t.getFullName());
    private final ComboBox<Room> roomBox = Ui.combo(r -> "Room " + r.getRoomNumber() + "  -  " + r.getRoomType()
            + "  -  " + Ui.peso(r.getMonthlyRate()) + "  (" + (r.getCapacity() - r.getOccupants()) + " bed(s) left)");
    private final DatePicker moveIn = new DatePicker(LocalDate.now());
    private final Label roomInfo = new Label("Select a tenant first, then choose from the available rooms.");
    private final TableView<Assignment> table = Ui.table();

    public AssignRoomsView() {
        super("Assign Rooms", "Place tenants in available rooms and manage move-outs");

        tenantBox.setPromptText("Tenant without a room");
        roomBox.setPromptText("Available room");
        roomBox.disableProperty().bind(tenantBox.valueProperty().isNull());
        roomInfo.setWrapText(true);
        roomInfo.getStyleClass().add("muted");
        roomBox.valueProperty().addListener((o, a, r) -> {
            if (r != null) {
                roomInfo.setText("Capacity " + r.getCapacity() + "  |  Occupied " + r.getOccupants()
                        + "  |  " + Ui.peso(r.getMonthlyRate()) + " per month");
            }
        });

        Button assign = Ui.primary("Assign tenant to room");
        assign.setMaxWidth(Double.MAX_VALUE);
        assign.setOnAction(Ui.safe(this::assign));

        VBox formCard = Ui.card(Ui.cardTitle("New assignment"), Ui.field("Tenant", tenantBox),
                Ui.field("Available room", roomBox), roomInfo, Ui.field("Move-in date", moveIn), assign);
        formCard.setPrefWidth(370);
        formCard.setMinWidth(370);
        formCard.setMaxHeight(VBox.USE_PREF_SIZE);

        Ui.addColumns(table,
                Ui.col("Tenant", 200, Assignment::getTenantName),
                Ui.col("Room", 70, Assignment::getRoomNumber),
                Ui.col("Type", 90, Assignment::getRoomType),
                Ui.col("Move-in", 100, a -> a.getMoveInDate().toString()),
                Ui.col("Rate / month", 120, a -> Ui.peso(a.getMonthlyRate())));
        Button end = Ui.danger("End assignment (move out)");
        end.setOnAction(Ui.safe(this::endAssignment));
        VBox tableCard = Ui.card(Ui.row(10, Ui.cardTitle("Current assignments"), Ui.spacer(), end), table);
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        HBox layout = new HBox(18, formCard, tableCard);
        getChildren().add(Ui.grow(layout));
        refresh();
    }

    @Override
    public void refresh() {
        tenantBox.getItems().setAll(tenantDao.findUnassigned());
        roomBox.getItems().setAll(roomDao.findAll().stream().filter(Room::hasVacancy).toList());
        table.getItems().setAll(dao.findActive());
        tenantBox.setValue(null);
        roomBox.setValue(null);
        roomInfo.setText("Select a tenant first, then choose from the available rooms.");
    }

    private void assign() {
        Tenant t = tenantBox.getValue();
        Room r = roomBox.getValue();
        LocalDate date = moveIn.getValue();
        if (t == null) throw new IllegalArgumentException("Please select a tenant.");
        if (r == null) throw new IllegalArgumentException("Please select a room.");
        if (date == null) throw new IllegalArgumentException("Please enter the move-in date.");
        if (Ui.confirm("Assign " + t.getFullName() + " to Room " + r.getRoomNumber() + " starting " + date + "?")) {
            dao.assign(t.getId(), r.getId(), date);
            Ui.info(t.getFullName() + " is now assigned to Room " + r.getRoomNumber() + ".");
            refresh();
        }
    }

    private void endAssignment() {
        Assignment a = table.getSelectionModel().getSelectedItem();
        if (a == null) throw new IllegalArgumentException("Please select an assignment in the table first.");
        if (Ui.confirm("Move " + a.getTenantName() + " out of Room " + a.getRoomNumber() + " today?")) {
            dao.end(a.getId(), LocalDate.now());
            refresh();
        }
    }
}
