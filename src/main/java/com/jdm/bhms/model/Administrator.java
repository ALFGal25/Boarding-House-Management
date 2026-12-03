package com.jdm.bhms.model;

import java.util.EnumSet;
import java.util.Set;

/** Matches the generalization arrow in the use case diagram: an Administrator can do everything Staff can. */
public class Administrator extends Staff {
    public Administrator(int id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    protected Set<Permission> permissions() {
        Set<Permission> all = EnumSet.copyOf(super.permissions());
        all.add(Permission.MANAGE_TENANTS);
        all.add(Permission.GENERATE_REPORTS);
        return all;
    }
}
