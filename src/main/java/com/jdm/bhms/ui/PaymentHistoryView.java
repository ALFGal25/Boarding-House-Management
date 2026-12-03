package com.jdm.bhms.ui;

import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.model.Payment;
import com.jdm.bhms.model.TenantAccount;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;

import java.math.BigDecimal;
import java.util.List;

/** Feature 10: View payment details (Tenant). */
public class PaymentHistoryView extends BaseView {
    private final TenantAccount tenant;
    private final PaymentDAO dao = new PaymentDAO();
    private final TableView<Payment> table = Ui.table();
    private final FlowPane stats = new FlowPane(16, 16);

    public PaymentHistoryView(TenantAccount tenant) {
        super("Payment History", "Every payment recorded under your account");
        this.tenant = tenant;
        Ui.addColumns(table,
                Ui.col("Date paid", 110, p -> p.getPaidOn().toString()),
                Ui.col("For month", 100, Payment::getBillingMonth),
                Ui.col("Room", 70, Payment::getRoomNumber),
                Ui.col("Amount", 120, p -> Ui.peso(p.getAmount())),
                Ui.col("Method", 120, Payment::getMethod),
                Ui.col("Recorded by", 120, Payment::getRecordedBy));
        getChildren().addAll(stats, Ui.grow(Ui.card(Ui.cardTitle("Payments"), table)));
        refresh();
    }

    @Override
    public void refresh() {
        List<Payment> payments = dao.findByTenant(tenant.getTenantId());
        table.getItems().setAll(payments);
        BigDecimal total = payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.getChildren().setAll(
                Ui.statCard("Total paid", Ui.peso(total), "accent-green"),
                Ui.statCard("Payments made", String.valueOf(payments.size()), "accent-blue"));
    }
}
