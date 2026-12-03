package com.jdm.bhms.ui;

import com.jdm.bhms.dao.ReservationDAO;
import com.jdm.bhms.dao.RoomDAO;
import com.jdm.bhms.model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer (no login): Features 8 and 9. Browse room availability and reserve a room.
 * "Reserve Room" includes "View Room Availability" as in the use case diagram.
 */
public class CustomerPortalView extends BorderPane {
    private static final String ALL_TYPES = "All room types";
    private final RoomDAO roomDao = new RoomDAO();
    private final ReservationDAO reservationDao = new ReservationDAO();
    private final FlowPane cards = new FlowPane(18, 18);
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final CheckBox onlyFree = new CheckBox("Only show rooms with free beds");
    private List<Room> rooms = new ArrayList<>();

    public CustomerPortalView(Runnable onBack) {
        getStyleClass().add("page");

        Label title = new Label("Available Rooms");
        title.getStyleClass().add("page-title");
        Label sub = new Label("Browse our rooms and reserve a bed. Staff will confirm your reservation.");
        sub.getStyleClass().add("page-subtitle");
        Button back = Ui.secondary("\u2190 Back to sign in");
        back.setOnAction(e -> onBack.run());
        HBox top = new HBox(new VBox(3, title, sub), Ui.spacer(), back);
        top.setAlignment(Pos.CENTER_LEFT);
        top.getStyleClass().add("topbar");
        setTop(top);

        onlyFree.setSelected(true);
        typeBox.setValue(ALL_TYPES);
        typeBox.valueProperty().addListener((o, a, b) -> render());
        onlyFree.selectedProperty().addListener((o, a, b) -> render());
        HBox filters = Ui.row(18, Ui.field("Room type", typeBox), onlyFree);
        filters.setAlignment(Pos.BOTTOM_LEFT);

        cards.setPadding(new Insets(4));
        VBox content = new VBox(18, filters, cards);
        content.setPadding(new Insets(24, 32, 24, 32));
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("page-scroll");
        setCenter(scroll);
        load();
    }

    private void load() {
        rooms = roomDao.findAll();
        String selected = typeBox.getValue();
        typeBox.getItems().setAll(ALL_TYPES);
        rooms.stream().map(Room::getRoomType).distinct().sorted().forEach(typeBox.getItems()::add);
        typeBox.setValue(typeBox.getItems().contains(selected) ? selected : ALL_TYPES);
        render();
    }

    private void render() {
        String type = typeBox.getValue();
        cards.getChildren().clear();
        for (Room r : rooms) {
            if (type != null && !ALL_TYPES.equals(type) && !r.getRoomType().equals(type)) continue;
            if (onlyFree.isSelected() && r.getAvailableSlots() <= 0) continue;
            cards.getChildren().add(card(r));
        }
        if (cards.getChildren().isEmpty()) {
            Label none = new Label("No rooms match your filters right now.");
            none.getStyleClass().add("muted");
            cards.getChildren().add(none);
        }
    }

    private VBox card(Room r) {
        Label number = new Label("Room " + r.getRoomNumber());
        number.getStyleClass().add("room-number");
        HBox head = new HBox(8, number, Ui.spacer(), Ui.badge(r.getStatus()));
        head.setAlignment(Pos.CENTER_LEFT);
        Label type = new Label(r.getRoomType() + "  |  capacity " + r.getCapacity());
        type.getStyleClass().add("muted");
        Label rate = new Label(Ui.peso(r.getMonthlyRate()) + " / month");
        rate.getStyleClass().add("room-rate");
        Label slots = new Label(r.getAvailableSlots() + " of " + r.getCapacity() + " bed(s) available");
        Label desc = new Label(r.getDescription());
        desc.setWrapText(true);
        desc.getStyleClass().add("muted");
        Button reserve = Ui.primary("Reserve this room");
        reserve.setMaxWidth(Double.MAX_VALUE);
        reserve.setDisable(r.getAvailableSlots() <= 0);
        reserve.setOnAction(Ui.safe(() -> reserve(r)));

        VBox box = new VBox(8, head, type, rate, slots, desc, reserve);
        box.getStyleClass().add("room-card");
        box.setPrefWidth(280);
        box.setMinWidth(280);
        return box;
    }

    private void reserve(Room room) {
        TextField name = new TextField();
        name.setPromptText("Your full name");
        TextField contact = new TextField();
        contact.setPromptText("e.g. 0917 123 4567");
        DatePicker moveIn = new DatePicker(LocalDate.now().plusDays(7));
        VBox form = new VBox(12, Ui.field("Full name", name), Ui.field("Contact number", contact),
                Ui.field("Preferred move-in date", moveIn));
        form.setPrefWidth(380);

        boolean saved = Ui.form("Reserve Room " + room.getRoomNumber(), "Submit reservation", form, () -> {
            String n = Ui.required(name, "Full name");
            String c = Ui.required(contact, "Contact number");
            if (!c.matches("[0-9+\\-() ]{7,20}")) {
                throw new IllegalArgumentException("Contact number should contain only digits, spaces, + - ( ).");
            }
            LocalDate date = moveIn.getValue();
            if (date == null || date.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Choose a move-in date that is today or later.");
            }
            reservationDao.create(n, c, room.getId(), date);
        });
        if (saved) {
            Ui.info("Your reservation for Room " + room.getRoomNumber() + " was submitted.\n"
                    + "The boarding house staff will contact you to confirm.");
            load();
        }
    }
}
