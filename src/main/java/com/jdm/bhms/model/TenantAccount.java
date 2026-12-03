package com.jdm.bhms.model;

import java.util.EnumSet;
import java.util.Set;

public class TenantAccount extends User {
    private final int tenantId;

    public TenantAccount(int id, String username, String fullName, int tenantId) {
        super(id, username, fullName);
        this.tenantId = tenantId;
    }

    public int getTenantId() { return tenantId; }

    @Override
    public Role getRole() { return Role.TENANT; }

    @Override
    protected Set<Permission> permissions() {
        return EnumSet.of(Permission.VIEW_OWN_RENTAL, Permission.VIEW_OWN_PAYMENTS, Permission.PAY_RENT);
    }
}
