# Boarding House Management System
CSIT228 Object-Oriented Programming 2 | Group JDM | Section G01

A JavaFX desktop app (Java 17 + MySQL/MariaDB) built from the project documentation (Parts 1 to 3).

## What you need
- JDK 17 or newer
- Maven 3.8+
- MySQL or MariaDB running (XAMPP is fine: start the MySQL module)

## Run it
1. Start MySQL. If your root user has a password, edit `src/main/resources/db.properties`.
2. In this folder run:
   ```
   mvn javafx:run
   ```
   The database `bhms`, all tables and demo data are created automatically on first run.

In IntelliJ / NetBeans: open the folder as a Maven project and run `com.jdm.bhms.Launcher`.

## Demo accounts
| Role | Username | Password |
|---|---|---|
| Administrator | admin | admin123 |
| Boarding House Staff | staff | staff123 |
| Tenant | created by the admin in the Tenants screen | set by the admin |
| Customer | no login: click "Browse available rooms" on the sign-in screen | |

## Features vs. documentation (Part 2.2)
| # | Feature | Screen | Who |
|---|---|---|---|
| 1 | Log in | Sign in | Admin, Staff, Tenant |
| 2 | Manage tenant records | Tenants | Admin |
| 3 | Generate payment report | Reports (with CSV export) | Admin |
| 4 | Manage room information | Rooms | Admin, Staff |
| 5 | Record rental payments | Payments > Record Payment | Admin, Staff |
| 6 | Assign tenants to available rooms | Assign Rooms | Admin, Staff |
| 7 | Monitor rental payments | Payments > Monitor Payments | Admin, Staff |
| 8 | View room availability | Rooms / Customer portal | Admin, Staff, Customer |
| 9 | Reserve a room | Customer portal (staff review in Reservations) | Customer |
| 10 | View payment details | Payment History | Tenant |
| 11 | Pay rent | Pay Rent | Tenant |
| 12 | View rental details | My Rental | Tenant |

## OOP design (useful for Part 4: Class Diagram)
- `User` (abstract) <- `Staff` <- `Administrator` (same generalization as the use case diagram), and `User` <- `TenantAccount`
- Each user class overrides `getRole()` and `permissions()` (polymorphism); the sidebar is built from `user.can(Permission)`
- Entities: `Tenant`, `Room`, `Assignment`, `Payment`, `Reservation`, `BalanceRow`
- DAO classes (`TenantDAO`, `RoomDAO`, ...) hold all SQL; screens never touch SQL
- `BaseView` (abstract) is the parent of every screen; `Ui` holds shared widgets and dialogs

## Database (useful for Part 5)
See `database/schema.sql`: tenants, users, rooms, assignments, payments, reservations.

## Notes
- Passwords are stored as salted PBKDF2 hashes.
- A tenant only ever sees data tied to their own tenant id.
- Payments cannot exceed the remaining rent for that month.
- Pending/confirmed reservations hold a bed so a room cannot be double booked.
