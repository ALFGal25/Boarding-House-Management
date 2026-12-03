package com.jdm.bhms.ui;

import com.jdm.bhms.dao.PaymentDAO;
import com.jdm.bhms.dao.ReservationDAO;
import com.jdm.bhms.dao.RoomDAO;
import com.jdm.bhms.model.BalanceRow;
import com.jdm.bhms.model.Room;
import javafx.scene.control.TableView;
import javafx.scene.layout.FlowPane;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public class DashboardView extends BaseView {
    private final RoomDAO roomDao = new RoomDAO();
    private final PaymentDAO paymentDao = new PaymentDAO();
    private final ReservationDAO reservationDao = new ReservationDAO();
    private final FlowPane stats = new FlowPane(16, 16);
    private final TableView<BalanceRow> table = Ui.table();

    public DashboardView() {
        super("Dashboard", "Rooms, tenants and " + Ui.month(YearMonth.now()) + " payments at a glance");
        Ui.addColumns(table,
                Ui.col("Tenant", 220, BalanceRow::getTenantName),
                Ui.col("Room", 80, BalanceRow::getRoomNumber),
                Ui.col("Rent due", 120, r -> Ui.peso(r.getDue())),
                Ui.col("Paid", 120, r -> Ui.peso(r.getPaid())),
                Ui.col("Balance", 120, r -> Ui.peso(r.getBalance())),
                Ui.badgeCol("Status", 110, BalanceRow::getStatus));
        getChildren().addAll(stats,
                Ui.grow(Ui.card(Ui.cardTitle("Rent that still needs attention this month"), table)));
        refresh();
    }

    @Override
    public void refresh() {
        List<Room> rooms = roomDao.findAll();
        int beds = rooms.stream().mapToInt(Room::getCapacity).sum();
        int occupied = rooms.stream().mapToInt(Room::getOccupants).sum();
        int free = rooms.stream().mapToInt(Room::getAvailableSlots).sum();

        List<BalanceRow> rows = paymentDao.balances(YearMonth.now());
        BigDecimal collected = rows.stream().map(BalanceRow::getPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outstanding = rows.stream().map(BalanceRow::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        long pending = reservationDao.findAll().stream().filter(r -> "PENDING".equals(r.getStatus())).count();

        stats.getChildren().setAll(
                Ui.statCard("Rooms", String.valueOf(rooms.size()), "accent-blue"),
                Ui.statCard("Beds occupied", occupied + " / " + beds, "accent-blue"),
                Ui.statCard("Free beds", String.valueOf(free), "accent-green"),
                Ui.statCard("Collected this month", Ui.peso(collected), "accent-green"),
                Ui.statCard("Outstanding", Ui.peso(outstanding), "accent-red"),
                Ui.statCard("Pending reservations", String.valueOf(pending), "accent-amber"));

        table.getItems().setAll(rows.stream().filter(r -> r.getBalance().signum() > 0).toList());
    }
}
