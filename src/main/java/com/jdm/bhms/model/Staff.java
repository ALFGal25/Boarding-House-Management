package com.jdm.bhms.model;

import java.util.EnumSet;
import java.util.Set;

public class Staff extends User {
    public Staff(int id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    public Role getRole() { return Role.STAFF; }

    @Override
    protected Set<Permission> permissions() {
        return EnumSet.of(Permission.VIEW_AVAILABILITY, Permission.MANAGE_ROOMS, Permission.ASSIGN_ROOMS,
                Permission.RECORD_PAYMENTS, Permission.MONITOR_PAYMENTS, Permission.MANAGE_RESERVATIONS);
    }
}
