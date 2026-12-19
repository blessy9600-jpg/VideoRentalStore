# Video Rental Store - Desktop Application (Java + JDBC + MySQL + Linked List)

Modern dark "cinema" dashboard built with plain Java Swing (custom painted - no extra UI library needed).

**Pages:** Dashboard - Movie Management - Member Management - Rental Management - Fine Management - Reports - Settings - Exit

**Data structure:** every module (movie, member, store, rental, fine) keeps its records in a hand-written
singly linked list (`src/ds/SinglyLinkedList.java`) and mirrors every change to MySQL with JDBC.

## Run in VS Code (Windows)

1. Install **JDK 11 or newer** and **MySQL 8**. In VS Code install *Extension Pack for Java*.
2. Open this folder in VS Code (`File > Open Folder`).
3. In **MySQL Workbench** open `sql/schema.sql` and press the lightning button (creates `video_rental_db`).
   (If you already have the database from the earlier website project, you can skip this - the app adds the new
   `language` column by itself.)
4. Download **MySQL Connector/J** (platform independent `.zip`), take the file `mysql-connector-j-x.x.x.jar`
   and put that **.jar file** inside the `lib` folder.
5. Open `db.properties` and set your MySQL `db.user` and `db.password`.
6. Press **Run** on the `Run Desktop App (ui.DesktopApp)` configuration (Run and Debug panel), or double-click `run.bat`.

The first start fills the database with sample movies, members, rentals and one fine.

## Business rules
- A movie with no free copy cannot be issued. Max 3 active rentals per member.
- A member with an unpaid fine cannot rent. Fine = Rs. 10 per late day, created automatically on a late return.
- Renew: 1-7 extra days, only while the rental is not overdue.
- Movies / members / stores that have related records cannot be deleted (foreign keys protect the data).
- *Settings > Store Calendar* moves the store date forward so you can demonstrate overdue rentals and fines.

## Folder structure
`src/ds` linked list - `src/model` classes - `src/dao` JDBC - `src/service` business rules - `src/ui` desktop screens
