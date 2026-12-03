# Library System

Desktop application for managing a small library: books, members and loans.
Written in Java with a JavaFX interface and a MySQL database accessed through JDBC.

## Requirements

- JDK 25 or newer
- JavaFX SDK 25
- MySQL Server 8+ and MySQL Connector/J
- VS Code with Extension Pack for Java

## Setup

1. Download JavaFX SDK from https://gluonhq.com/products/javafx/, unzip it into `lib/`
   and rename the folder to `javafx-sdk` (so the path is `lib/javafx-sdk/lib/...`).
2. Put the MySQL connector jar (`mysql-connector-java-5.1.49-bin.jar`) into `lib/`.
3. In MySQL Workbench create the database `library_db` with these tables:

```sql
CREATE TABLE books (
    book_id   INT PRIMARY KEY AUTO_INCREMENT,
    type      VARCHAR(10)  NOT NULL DEFAULT 'BOOK',
    title     VARCHAR(100) NOT NULL,
    author    VARCHAR(60)  NOT NULL,
    year      INT,
    available BOOLEAN DEFAULT TRUE
);

CREATE TABLE members (
    member_id INT PRIMARY KEY AUTO_INCREMENT,
    name      VARCHAR(60) NOT NULL,
    email     VARCHAR(60)
);

CREATE TABLE loans (
    loan_id     INT PRIMARY KEY AUTO_INCREMENT,
    book_id     INT  NOT NULL,
    member_id   INT  NOT NULL,
    loan_date   DATE NOT NULL,
    due_date    DATE NOT NULL,
    return_date DATE,
    FOREIGN KEY (book_id)   REFERENCES books(book_id),
    FOREIGN KEY (member_id) REFERENCES members(member_id)
);
```

4. Open `src/library/db/DatabaseManager.java` and set `USER` and `PASSWORD`
   to your MySQL login.

## Run

Open the project folder in VS Code, go to Run and Debug and start "Library System".

From the command line (Windows, run from the project folder):

```
javac -d bin -cp "lib/*" --module-path lib/javafx-sdk/lib --add-modules javafx.controls src/library/*.java src/library/*/*.java
java -cp "bin;lib/*" --module-path lib/javafx-sdk/lib --add-modules javafx.controls library.LibraryApp
```

## Project structure

```
src/library/
    LibraryApp.java      main window
    db/                  database connection
    model/               LibraryItem, Book, Magazine, ItemFactory, Member, Loan
    dao/                 Dao interface and SQL queries (CRUD) for each table
    exception/           custom exceptions
    ui/                  JavaFX panes and dialogs
lib/                     MySQL connector and JavaFX SDK
.vscode/                 VS Code run settings
```

## Libraries

- JavaFX 25 (javafx.controls)
- MySQL Connector/J 5.1.49
