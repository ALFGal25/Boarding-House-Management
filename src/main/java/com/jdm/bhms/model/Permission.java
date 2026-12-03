package com.jdm.bhms.model;

/** One permission per feature in the documentation (Part 2.2). */
public enum Permission {
    MANAGE_TENANTS,       // Feature 2
    GENERATE_REPORTS,     // Feature 3
    MANAGE_ROOMS,         // Feature 4
    RECORD_PAYMENTS,      // Feature 5
    ASSIGN_ROOMS,         // Feature 6
    MONITOR_PAYMENTS,     // Feature 7
    VIEW_AVAILABILITY,    // Feature 8
    MANAGE_RESERVATIONS,  // staff side of Feature 9
    VIEW_OWN_PAYMENTS,    // Feature 10
    PAY_RENT,             // Feature 11
    VIEW_OWN_RENTAL       // Feature 12
}
