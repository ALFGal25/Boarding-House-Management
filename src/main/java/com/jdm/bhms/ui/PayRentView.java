package com.jdm.bhms.ui;

import com.jdm.bhms.dao.AssignmentDAO;
import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.model.Assignment;
import com.jdm.bhms.model.TenantAccount;
import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/** Feature 11: Pay rent (Tenant). Payments are recorded straight away (no real payment gateway). */
public class PayRentView extends BaseView {
    private final TenantAccount tenant;
    private final PaymentDAO dao = new PaymentDAO();
    private final ComboBox<YearMonth> monthBox = Ui.monthCombo();
    private final TextField amount = new TextField();
    private final ComboBox<String> method = new ComboBox<>(FXCollections.observableArrayList(
            "GCash", "Maya", "Bank Transfer", "Credit / Debit Card"));
    private final Label summary = new Label();
    private Assignment assignment;

    public PayRentView(TenantAccount tenant) {
        super("Pay Rent", "Settle your monthly rent");
        this.tenant = tenant;
        refresh();
    }

    @Override
    public void refresh() {
        getChildren().removeIf(n -> n instanceof VBox);
        assignment = new AssignmentDAO().findActiveByTenant(tenant.getTenantId()).orElse(null);
        if (assignment == null) {
            Label none = new Label("You do not have a room yet, so there is no rent to pay.");
            getChildren().add(Ui.card(Ui.cardTitle("Nothing to pay"), none));
            return;
        }
        method.setValue("GCash");
        method.setMaxWidth(Double.MAX_VALUE);
        summary.setWrapText(true);
        summary.getStyleClass().add("muted");
        monthBox.valueProperty().addListener((o, a, b) -> updateSummary());

        Button pay = Ui.primary("Pay now");
        pay.setMaxWidth(Double.MAX_VALUE);
        pay.setOnAction(Ui.safe(this::pay));
        Label note = new Label("Demo system: the payment is recorded immediately and no real money is moved.");
        note.setWrapText(true);
        note.getStyleClass().add("muted");

        VBox card = Ui.card(Ui.cardTitle("Room " + assignment.getRoomNumber() + "  -  " + Ui.peso(assignment.getMonthlyRate()) + " per month"),
                Ui.field("Rent for month", monthBox), summary, Ui.field("Amount (PHP)", amount),
                Ui.field("Payment method", method), pay, note);
        card.setMaxWidth(440);
        getChildren().add(card);
        updateSummary();
    }

    private void updateSummary() {
        BigDecimal remaining = dao.remaining(assignment.getId(), monthBox.getValue());
        summary.setText("Remaining for " + Ui.month(monthBox.getValue()) + ": " + Ui.peso(remaining));
        amount.setText(remaining.signum() > 0 ? remaining.toPlainString() : "");
    }

    private void pay() {
        BigDecimal value = Ui.parseMoney(amount.getText());
        YearMonth month = monthBox.getValue();
        if (Ui.confirm("Pay " + Ui.peso(value) + " for " + Ui.month(month) + " using " + method.getValue() + "?")) {
            dao.record(assignment.getId(), value, month, method.getValue(), LocalDate.now(), tenant.getUsername());
            Ui.info("Payment successful. Thank you!");
            updateSummary();
        }
    }
}
