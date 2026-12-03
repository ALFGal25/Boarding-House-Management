package com.jdm.bhms.ui;

import com.jdm.bhms.dao.AssignmentDAO;
import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.model.Assignment;
import com.jdm.bhms.model.BalanceRow;
import com.jdm.bhms.model.Payment;
import com.jdm.bhms.model.User;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Features 5 and 7: record rental payments and monitor who has paid (Administrator, Staff). */
public class PaymentsView extends BaseView {
    private final PaymentDAO paymentDao = new PaymentDAO();
    private final AssignmentDAO assignmentDao = new AssignmentDAO();
    private final User user;

    // Record tab
    private final ComboBox<Assignment> tenantBox = Ui.combo(a -> a.getTenantName() + "  -  Room " + a.getRoomNumber());
    private final ComboBox<YearMonth> monthBox = Ui.monthCombo();
    private final TextField amount = new TextField();
    private final ComboBox<String> method = new ComboBox<>(FXCollections.observableArrayList(
            "Cash", "GCash", "Maya", "Bank Transfer"));
    private final DatePicker paidOn = new DatePicker(LocalDate.now());
    private final Label summary = new Label("Select a tenant and a month.");
    private final TableView<Payment> recent = Ui.table();

    // Monitor tab
    private final ComboBox<YearMonth> monitorMonth = Ui.monthCombo();
    private final ComboBox<String> statusFilter = new ComboBox<>(FXCollections.observableArrayList(
            "All", "Paid", "Partial", "Unpaid", "Overdue"));
    private final TableView<BalanceRow> monitor = Ui.table();
    private final Label totals = new Label();

    public PaymentsView(User user) {
        super("Payments", "Record rent payments and monitor who has paid");
        this.user = user;

        TabPane tabs = new TabPane(new Tab("Record Payment", buildRecordTab()), new Tab("Monitor Payments", buildMonitorTab()));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        getChildren().add(Ui.grow(tabs));

        tenantBox.valueProperty().addListener((o, a, b) -> updateSummary());
        monthBox.valueProperty().addListener((o, a, b) -> updateSummary());
        monitorMonth.valueProperty().addListener((o, a, b) -> loadMonitor());
        statusFilter.valueProperty().addListener((o, a, b) -> loadMonitor());
        refresh();
    }

    private VBox buildRecordTab() {
        method.setValue("Cash");
        method.setMaxWidth(Double.MAX_VALUE);
        summary.setWrapText(true);
        summary.getStyleClass().add("muted");

        Button record = Ui.primary("Record payment");
        record.setMaxWidth(Double.MAX_VALUE);
        record.setOnAction(Ui.safe(this::record));

        VBox form = Ui.card(Ui.cardTitle("New payment"), Ui.field("Tenant", tenantBox), Ui.field("Rent for month", monthBox),
                summary, Ui.field("Amount (PHP)", amount), Ui.field("Payment method", method),
                Ui.field("Date paid", paidOn), record);
        form.setPrefWidth(370);
        form.setMinWidth(370);
        form.setMaxHeight(VBox.USE_PREF_SIZE);

        Ui.addColumns(recent,
                Ui.col("Date", 100, p -> p.getPaidOn().toString()),
                Ui.col("Tenant", 190, Payment::getTenantName),
                Ui.col("Room", 70, Payment::getRoomNumber),
                Ui.col("For month", 90, Payment::getBillingMonth),
                Ui.col("Amount", 110, p -> Ui.peso(p.getAmount())),
                Ui.col("Method", 110, Payment::getMethod),
                Ui.col("Recorded by", 110, Payment::getRecordedBy));
        VBox history = Ui.card(Ui.cardTitle("Recent payments"), recent);
        HBox.setHgrow(history, Priority.ALWAYS);

        HBox layout = new HBox(18, form, history);
        layout.setPadding(new Insets(16, 0, 0, 0));
        return new VBox(Ui.grow(layout));
    }

    private VBox buildMonitorTab() {
        statusFilter.setValue("All");
        Ui.addColumns(monitor,
                Ui.col("Tenant", 220, BalanceRow::getTenantName),
                Ui.col("Room", 80, BalanceRow::getRoomNumber),
                Ui.col("Rent due", 120, r -> Ui.peso(r.getDue())),
                Ui.col("Paid", 120, r -> Ui.peso(r.getPaid())),
                Ui.col("Balance", 120, r -> Ui.peso(r.getBalance())),
                Ui.badgeCol("Status", 110, BalanceRow::getStatus));
        totals.getStyleClass().add("muted");
        HBox bar = Ui.row(10, Ui.field("Month", monitorMonth), Ui.field("Status", statusFilter), Ui.spacer(), totals);
        VBox card = Ui.grow(Ui.card(bar, monitor));
        VBox wrap = new VBox(card);
        wrap.setPadding(new Insets(16, 0, 0, 0));
        VBox.setVgrow(wrap, Priority.ALWAYS);
        return wrap;
    }

    @Override
    public void refresh() {
        tenantBox.getItems().setAll(assignmentDao.findActive());
        recent.getItems().setAll(paymentDao.recent(30));
        loadMonitor();
        updateSummary();
    }

    private void updateSummary() {
        Assignment a = tenantBox.getValue();
        YearMonth m = monthBox.getValue();
        if (a == null || m == null) {
            summary.setText("Select a tenant and a month.");
            amount.clear();
            return;
        }
        BigDecimal remaining = paymentDao.remaining(a.getId(), m);
        summary.setText("Monthly rent " + Ui.peso(a.getMonthlyRate()) + "  |  Remaining for " + Ui.month(m) + ": " + Ui.peso(remaining));
        amount.setText(remaining.signum() > 0 ? remaining.toPlainString() : "");
    }

    private void record() {
        Assignment a = tenantBox.getValue();
        if (a == null) throw new IllegalArgumentException("Please select a tenant.");
        BigDecimal value = Ui.parseMoney(amount.getText());
        paymentDao.record(a.getId(), value, monthBox.getValue(), method.getValue(), paidOn.getValue(), user.getUsername());
        Ui.info("Payment of " + Ui.peso(value) + " recorded for " + a.getTenantName() + ".");
        recent.getItems().setAll(paymentDao.recent(30));
        loadMonitor();
        updateSummary();
    }

    private void loadMonitor() {
        String filter = statusFilter.getValue();
        List<BalanceRow> rows = paymentDao.balances(monitorMonth.getValue()).stream()
                .filter(r -> filter == null || "All".equals(filter) || r.getStatus().equals(filter)).toList();
        monitor.getItems().setAll(rows);
        BigDecimal paid = rows.stream().map(BalanceRow::getPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = rows.stream().map(BalanceRow::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        totals.setText("Collected " + Ui.peso(paid) + "   |   Outstanding " + Ui.peso(balance));
    }
}
