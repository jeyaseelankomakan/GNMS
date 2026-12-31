# GNMS – Grama Niladhari Management System

Java Swing + MySQL/MariaDB. Open the folder in NetBeans (JDK 23 or newer).

## Setup

1. Start MySQL (XAMPP) and create the tables:
   `mysql -u root -p < database/schema.sql`
2. Copy `config.properties.example` to `config.properties` and fill in the database user and password.
   It is read from the working directory, or from the folder next to `GNMS.jar`.
   Do not commit it.
3. Run the project. If there are no users yet, the login screen asks you to create the first administrator.

### Using an existing database

`schema.sql` never changes existing tables. Passwords are now stored as hashes, so make room for them first:

```sql
ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL;
```

Existing plain-text passwords still work; each one is replaced by a hash at that user's next sign-in.

## Roles

| Role | Can do |
|---|---|
| admin | users, GN officers, clerks |
| gn_officer | everything about citizens: add, update, delete, search |
| clerk | view and add only; no certificates |

## Code

- `CrudForm`, `Field`, `Validator`: saving and checking on every management screen
- `SearchForm`, `Tables`, `Entity`: tables, columns and searching
- `Session`, `Accounts`, `Passwords`: sign-in and permissions
- `DB`, `DbErrors`: connection and error messages
- `UITheme`, `Dashboard`: look and home pages

## Tests

`test/gnms/GnmsTest.java` has a `main` method and needs no extra library. The `db` option also tests the
screens; it needs a **new, empty** import of `schema.sql` on a test server and refuses a database with users:

`java -Dgnms.config=test.properties -cp <classes and lib jars> gnms.GnmsTest db`
