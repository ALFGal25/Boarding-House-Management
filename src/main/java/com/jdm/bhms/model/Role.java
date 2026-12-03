package com.jdm.bhms.model;

public enum Role {
    ADMIN, STAFF, TENANT;

    public String label() {
        return switch (this) {
            case ADMIN -> "Administrator";
            case STAFF -> "Boarding House Staff";
            case TENANT -> "Tenant";
        };
    }
}
