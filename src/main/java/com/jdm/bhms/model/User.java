package com.jdm.bhms.model;

import java.util.Set;

/** Base class of every account that can log in. Subclasses decide what the user may do. */
public abstract class User {
    private final int id;
    private final String username;
    private final String fullName;

    protected User(int id, String username, String fullName) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }

    public abstract Role getRole();

    protected abstract Set<Permission> permissions();

    public final boolean can(Permission permission) {
        return permissions().contains(permission);
    }
}
