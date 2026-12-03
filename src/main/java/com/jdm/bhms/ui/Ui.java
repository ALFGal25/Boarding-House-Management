package com.jdm.bhms.ui;

import com.jdm.bhms.db.DataAccessException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/** Small helpers so every screen looks and behaves the same way. */
public final class Ui {
    public static final String CSS = Ui.class.getResource("/css/style.css").toExternalForm();
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy");

    private Ui() {}

    // ---------- text helpers ----------
    public static String peso(BigDecimal v) {
        return "\u20B1" + String.format("%,.2f", v == null ? BigDecimal.ZERO : v);
    }

    public static String month(YearMonth m) { return m.format(MONTH); }

    public static String title(String s) {
        return s == null || s.isEmpty() ? "" : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public static BigDecimal parseMoney(String text) {
        try {
            BigDecimal v = new BigDecimal(text.trim().replace(",", "").replace("\u20B1", ""));
            if (v.signum() <= 0) throw new IllegalArgumentException("Amount must be greater than zero.");
            return v.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Enter a valid amount, for example 2500.");
        }
    }

    public static String required(TextInputControl field, String label) {
        String v = field.getText() == null ? "" : field.getText().trim();
        if (v.isEmpty()) throw new IllegalArgumentException(label + " is required.");
        return v;
    }

    // ---------- layout helpers ----------
    public static Region spacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static <N extends Node> N grow(N node) {
        VBox.setVgrow(node, Priority.ALWAYS);
        return node;
    }

    public static VBox card(Node... children) {
        VBox box = new VBox(14, children);
        box.getStyleClass().add("card");
        return box;
    }

    public static Label cardTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("card-title");
        return l;
    }

    public static VBox statCard(String label, String value, String accent) {
        Label l = new Label(label.toUpperCase());
        l.getStyleClass().add("stat-label");
        Label v = new Label(value);
        v.getStyleClass().add("stat-value");
        VBox box = new VBox(6, l, v);
        box.getStyleClass().addAll("card", "stat-card", accent);
        return box;
    }

    public static VBox field(String label, Node input) {
        Label l = new Label(label.toUpperCase());
        l.getStyleClass().add("form-label");
        if (input instanceof Region r) r.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, l, input);
    }

    // ---------- buttons ----------
    private static Button button(String text, String style) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setCursor(Cursor.HAND);
        return b;
    }

    public static Button primary(String text) { return button(text, "btn-primary"); }
    public static Button secondary(String text) { return button(text, "btn-secondary"); }
    public static Button danger(String text) { return button(text, "btn-danger"); }

    /** Runs an action and shows friendly messages for validation or database problems. */
    public static EventHandler<ActionEvent> safe(Runnable action) {
        return e -> {
            try {
                action.run();
            } catch (IllegalArgumentException | DataAccessException ex) {
                error(ex.getMessage());
            }
        };
    }

    // ---------- combo boxes ----------
    public static <T> ComboBox<T> combo(Function<T, String> label) {
        ComboBox<T> cb = new ComboBox<>();
        cb.setConverter(new StringConverter<T>() {
            @Override public String toString(T o) { return o == null ? "" : label.apply(o); }
            @Override public T fromString(String s) { return null; }
        });
        cb.setMaxWidth(Double.MAX_VALUE);
        return cb;
    }

    public static <T> ComboBox<T> combo(Collection<T> items, Function<T, String> label) {
        ComboBox<T> cb = combo(label);
        cb.setItems(FXCollections.observableArrayList(items));
        return cb;
    }

    /** Months from next month back to 11 months ago, current month selected. */
    public static ComboBox<YearMonth> monthCombo() {
        List<YearMonth> months = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = 1; i >= -11; i--) months.add(now.plusMonths(i));
        ComboBox<YearMonth> cb = combo(months, Ui::month);
        cb.setValue(now);
        return cb;
    }

    // ---------- tables ----------
    public static <T> TableView<T> table() {
        TableView<T> t = new TableView<>();
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        t.setPlaceholder(new Label("Nothing to show yet."));
        VBox.setVgrow(t, Priority.ALWAYS);
        return t;
    }

    @SafeVarargs
    public static <T> void addColumns(TableView<T> table, TableColumn<T, String>... cols) {
        for (TableColumn<T, String> c : cols) table.getColumns().add(c);
    }

    public static <T> TableColumn<T, String> col(String title, double width, Function<T, String> value) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cd -> new SimpleStringProperty(value.apply(cd.getValue())));
        return c;
    }

    /** A column that shows its text as a coloured status pill. */
    public static <T> TableColumn<T, String> badgeCol(String title, double width, Function<T, String> value) {
        TableColumn<T, String> c = col(title, width, value);
        c.setCellFactory(tc -> new TableCell<T, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                setGraphic(empty || item == null ? null : badge(item));
            }
        });
        return c;
    }

    public static Label badge(String text) {
        Label l = new Label(text);
        String style = switch (text.toLowerCase()) {
            case "paid", "vacant", "confirmed", "completed" -> "badge-green";
            case "partial", "pending", "reserved", "partly occupied" -> "badge-amber";
            case "unpaid", "overdue", "full", "cancelled" -> "badge-red";
            default -> "badge-gray";
        };
        l.getStyleClass().addAll("badge", style);
        return l;
    }

    // ---------- dialogs ----------
    private static void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type, msg);
        a.setTitle(title);
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(CSS);
        a.showAndWait();
    }

    public static void info(String msg) { alert(Alert.AlertType.INFORMATION, "Boarding House", msg); }
    public static void error(String msg) { alert(Alert.AlertType.WARNING, "Please check", msg == null ? "Something went wrong." : msg); }

    public static boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setTitle("Please confirm");
        a.setHeaderText(null);
        a.getDialogPane().getStylesheets().add(CSS);
        return a.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    /**
     * Shows a form dialog. onSave runs when Save is pressed; if it throws a validation or database error
     * the message is shown and the dialog stays open. Returns true when saved.
     */
    public static boolean form(String title, String saveLabel, Node content, Runnable onSave) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(title);
        d.setHeaderText(null);
        ButtonType save = new ButtonType(saveLabel, ButtonBar.ButtonData.OK_DONE);
        d.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        d.getDialogPane().setContent(content);
        d.getDialogPane().getStylesheets().add(CSS);
        d.getDialogPane().getStyleClass().add("form-dialog");
        Button saveButton = (Button) d.getDialogPane().lookupButton(save);
        saveButton.getStyleClass().add("btn-primary");
        saveButton.addEventFilter(ActionEvent.ACTION, ev -> {
            try {
                onSave.run();
            } catch (IllegalArgumentException | DataAccessException ex) {
                ev.consume();
                error(ex.getMessage());
            }
        });
        return d.showAndWait().filter(b -> b == save).isPresent();
    }

    public static Insets pad(double v) { return new Insets(v); }

    public static HBox row(double spacing, Node... nodes) {
        HBox h = new HBox(spacing, nodes);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }
}
