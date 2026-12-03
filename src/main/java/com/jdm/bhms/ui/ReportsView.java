package com.jdm.bhms.ui;

import com.jdm.bhms.dao.AssignmentDAO;
import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.model.Assignment;
import com.jdm.bhms.model.BalanceRow;
import com.jdm.bhms.model.Room;
import com.jdm.bhms.dao.RoomDAO;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Feature 3: Generate payment report (Administrator). */
public class ReportsView extends BaseView {
    private static final String ALL = "All";
    private final PaymentDAO paymentDao = new PaymentDAO();

    private final ComboBox<YearMonth> month = Ui.monthCombo();
    private final ComboBox<String> tenantBox = new ComboBox<>();
    private final ComboBox<String> roomBox = new ComboBox<>();
    private final TableView<BalanceRow> table = Ui.table();
    private final FlowPane summary = new FlowPane(16, 16);
    private final Button export = Ui.secondary("Export CSV");
    private List<BalanceRow> current = new ArrayList<>();

    public ReportsView() {
        super("Payment Reports", "Choose a period, then generate the report");

        tenantBox.getItems().add(ALL);
        tenantBox.getItems().addAll(new AssignmentDAO().findActive().stream()
                .map(Assignment::getTenantName).distinct().sorted().toList());
        tenantBox.setValue(ALL);
        roomBox.getItems().add(ALL);
        roomBox.getItems().addAll(new RoomDAO().findAll().stream().map(Room::getRoomNumber).toList());
        roomBox.setValue(ALL);
        tenantBox.setMaxWidth(Double.MAX_VALUE);
        roomBox.setMaxWidth(Double.MAX_VALUE);

        Button generate = Ui.primary("Generate report");
        generate.setOnAction(Ui.safe(this::generate));
        export.setDisable(true);
        export.setOnAction(Ui.safe(this::exportCsv));

        Ui.addColumns(table,
                Ui.col("Tenant", 220, BalanceRow::getTenantName),
                Ui.col("Room", 80, BalanceRow::getRoomNumber),
                Ui.col("Rent due", 120, r -> Ui.peso(r.getDue())),
                Ui.col("Amount paid", 120, r -> Ui.peso(r.getPaid())),
                Ui.col("Unpaid balance", 130, r -> Ui.peso(r.getBalance())),
                Ui.badgeCol("Status", 110, BalanceRow::getStatus));
        table.setPlaceholder(new Label("Pick a month and click Generate report."));

        HBox filters = Ui.row(12, Ui.field("Month", month), Ui.field("Tenant", tenantBox), Ui.field("Room", roomBox));
        HBox bar = Ui.row(10, filters, Ui.spacer(), export, generate);
        bar.setAlignment(javafx.geometry.Pos.BOTTOM_LEFT);
        getChildren().addAll(Ui.card(bar), summary, Ui.grow(Ui.card(table)));
    }

    @Override
    public void refresh() { generate(); }

    private void generate() {
        YearMonth m = month.getValue();
        String tenant = tenantBox.getValue();
        String room = roomBox.getValue();
        current = paymentDao.balances(m).stream()
                .filter(r -> ALL.equals(tenant) || r.getTenantName().equals(tenant))
                .filter(r -> ALL.equals(room) || r.getRoomNumber().equals(room))
                .toList();
        table.getItems().setAll(current);
        export.setDisable(current.isEmpty());

        if (current.isEmpty()) {
            summary.getChildren().clear();
            Ui.info("No rental records match those filters for " + Ui.month(m) + ".");
            return;
        }
        BigDecimal due = current.stream().map(BalanceRow::getDue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paid = current.stream().map(BalanceRow::getPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal unpaid = current.stream().map(BalanceRow::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.getChildren().setAll(
                Ui.statCard("Total collected", Ui.peso(paid), "accent-green"),
                Ui.statCard("Unpaid balances", Ui.peso(unpaid), "accent-red"),
                Ui.statCard("Total rent due", Ui.peso(due), "accent-blue"),
                Ui.statCard("Tenants covered", String.valueOf(current.size()), "accent-blue"));
    }

    private void exportCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("payment-report-" + month.getValue() + ".csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV file", "*.csv"));
        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file == null) return;
        String csv = "Tenant,Room,Rent due,Amount paid,Unpaid balance,Status\n" + current.stream()
                .map(r -> String.join(",", quote(r.getTenantName()), quote(r.getRoomNumber()), r.getDue().toPlainString(),
                        r.getPaid().toPlainString(), r.getBalance().toPlainString(), r.getStatus()))
                .collect(Collectors.joining("\n"));
        try {
            Files.writeString(file.toPath(), csv, StandardCharsets.UTF_8);
            Ui.info("Report saved to " + file.getName());
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not save the file: " + e.getMessage());
        }
    }

    private String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
