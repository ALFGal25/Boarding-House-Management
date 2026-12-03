package com.jdm.bhms.ui;

import com.jdm.bhms.dao.AssignmentDAO;
import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.model.Assignment;
import com.jdm.bhms.model.BalanceRow;
import com.jdm.bhms.model.TenantAccount;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Optional;

/** Feature 12: View rental details (Tenant). A tenant only ever sees their own record. */
public class MyRentalView extends BaseView {
    private final TenantAccount tenant;
    private final VBox body = new VBox(18);

    public MyRentalView(TenantAccount tenant) {
        super("My Rental", "Your room and rent details");
        this.tenant = tenant;
        getChildren().add(body);
        refresh();
    }

    @Override
    public void refresh() {
        body.getChildren().clear();
        Optional<Assignment> found = new AssignmentDAO().findActiveByTenant(tenant.getTenantId());
        if (found.isEmpty()) {
            Label none = new Label("You have not been assigned to a room yet. Please contact the boarding house staff.");
            none.setWrapText(true);
            body.getChildren().add(Ui.card(Ui.cardTitle("No active rental"), none));
            return;
        }
        Assignment a = found.get();
        PaymentDAO payments = new PaymentDAO();
        YearMonth now = YearMonth.now();
        BigDecimal remaining = payments.remaining(a.getId(), now);
        BigDecimal paid = a.getMonthlyRate().subtract(remaining);
        BalanceRow row = new BalanceRow(a.getId(), a.getTenantId(), a.getTenantName(), a.getRoomNumber(),
                a.getMonthlyRate(), paid, now);

        FlowPane details = new FlowPane(36, 18,
                detail("Room", "Room " + a.getRoomNumber()),
                detail("Room type", a.getRoomType()),
                detail("Move-in date", a.getMoveInDate().toString()),
                detail("Monthly rent", Ui.peso(a.getMonthlyRate())));

        body.getChildren().addAll(
                Ui.card(Ui.cardTitle("Rental details"), details),
                new FlowPane(16, 16,
                        Ui.statCard("Paid this month", Ui.peso(paid), "accent-green"),
                        Ui.statCard("Remaining this month", Ui.peso(remaining), remaining.signum() > 0 ? "accent-red" : "accent-green"),
                        Ui.card(Ui.cardTitle("Status"), Ui.badge(row.getStatus()))));
    }

    static VBox detail(String label, String value) {
        Label l = new Label(label.toUpperCase());
        l.getStyleClass().add("form-label");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");
        return new VBox(4, l, v);
    }
}
