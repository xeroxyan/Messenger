# Library System

Desktop application for managing a small library: books and magazines, members and loans.
Written in Java with a JavaFX interface. All data is stored in a MySQL database and
accessed through JDBC.

## Problem statement

A small school or university library often keeps track of its books, readers and loans
on paper or in Excel. With such records it is hard to see which books are on loan right
now, who has not returned a book on time and how big the fine is. This program keeps
all this data in a MySQL database and shows it in a simple window with three tabs.
The user of the program is the librarian.

## Requirements

### Functional requirements

**Books tab**
- FR1. Show a list of all items (books and magazines) with ID, type, title, author, year,
  availability and loan period.
- FR2. Add a book or magazine.
- FR3. Delete an item without loan history (with confirmation). An item that has loans
  in the history cannot be deleted.

**Members tab**
- FR4. Show a list of all members with ID, name and email.
- FR5. Search members by name or email.
- FR6. Add a member, edit the selected member, delete the selected member (with
  confirmation). A member who has loans in the history cannot be deleted.

**Loans tab**
- FR7. Show a list of all loans with book title, member name, loan date, due date and
  return date.
- FR8. Filter loans: All / Active (not returned) / Overdue. Overdue loans are highlighted
  in red.
- FR9. Search loans by book title or member name.
- FR10. Issue an item to a member. Only available items are shown in the list.
  The due date is set automatically: 14 days for a book, 7 days for a magazine.
- FR11. Return the selected loan. If it is returned late, the program shows the fine:
  1000 sum per day for a book, 500 sum per day for a magazine.

**Input checks**
- FR12. Check the user input before saving:
  - title and author cannot be empty (max 100 and 60 characters);
  - year must be a number between 1000 and the current year;
  - member name cannot be empty, email must have a valid format (optional field);
  - an item that is already on loan cannot be issued again;
  - a loan cannot be returned twice.

### Non-functional requirements

- NFR1. All data is stored in a MySQL database and accessed through JDBC.
- NFR2. All queries with user input use `PreparedStatement` with parameters.
- NFR3. Issuing and returning an item are transactions: the changes in `loans` and
  `books` are saved together or not at all.
- NFR4. Invalid input and database errors are shown as clear error messages. If MySQL is
  not running or the login is wrong, the program shows one error message at startup
  and closes.

## Screenshots

| Books | Members |
|-------|---------|
| ![Books](docs/screenshots/01-books.png) | ![Members](docs/screenshots/02-members.png) |

| Loans | Issuing an item |
|-------|-----------------|
| ![Loans](docs/screenshots/03-loans.png) | ![Issue](docs/screenshots/06-issue.png) |

| Validation error | Delete blocked |
|------------------|----------------|
| ![Validation error](docs/screenshots/04-validation-error.png) | ![Delete blocked](docs/screenshots/05-delete-blocked.png) |

## Software needed

- JDK 25 or newer
- JavaFX SDK 25
- MySQL Server 8 or newer (MySQL Workbench is optional)
- MySQL Connector/J 5.1.49 (already included in `lib/`)
- VS Code with Extension Pack for Java

## Setup

1. Download JavaFX SDK from https://gluonhq.com/products/javafx/, unzip it into `lib/`
   and rename the folder to `javafx-sdk` (so the path is `lib/javafx-sdk/lib/...`).
2. Create the database: open `sql/library_db.sql` in MySQL Workbench and run it
   (Execute), or from the command line: `mysql -u root -p < sql/library_db.sql`.
   The script creates `library_db` with the tables `books`, `members`, `loans`
   and fills them with sample data. Running it again resets the database
   (all changes made in the program are lost).
3. Open `src/library/db/DatabaseManager.java` and set `USER` and `PASSWORD`
   to your MySQL login.

## Run

Open the project folder in VS Code, go to Run and Debug and start "Library System".

From the command line (Windows, run from the project folder):

```
javac -d bin -cp "lib/*" --module-path lib/javafx-sdk/lib --add-modules javafx.controls src/library/*.java src/library/*/*.java
java -cp "bin;lib/*" --module-path lib/javafx-sdk/lib --add-modules javafx.controls library.LibraryApp
```

On macOS or Linux use `:` instead of `;` in the classpath (`"bin:lib/*"`).

## User guide

**Add a book**
1. Open the Books tab.
2. Enter the title, author and year, choose the type (BOOK or MAGAZINE).
3. Click Add. The new item appears in the table.

**Add a member**
1. Open the Members tab.
2. Enter the name and, if you want, the email.
3. Click Add.

**Issue a book**
1. Open the Loans tab.
2. Choose an available item and a member in the Issue Item form.
3. Click Issue. The program shows the due date.

**Return a book and see the fine**
1. Open the Loans tab and select the loan in the table.
2. Click Return selected.
3. The program says that the item was returned on time, or shows the fine if it is late.

**Find overdue loans**
1. Open the Loans tab.
2. In "Show" choose Overdue. Overdue loans are shown in red.
3. To find one member or book, type the name or title in "Search" and click Search.

## Project structure

```
src/library/
    LibraryApp.java                  main window with three tabs, database check at startup
    db/
        DatabaseManager.java         opens a JDBC connection to library_db
    model/
        LibraryItem.java             abstract base class of all items
        Book.java                    item with 14 loan days and 1000 sum fine per day
        Magazine.java                item with 7 loan days and 500 sum fine per day
        ItemFactory.java             creates a Book or Magazine from its type
        Member.java                  library member
        Loan.java                    loan of one item to one member
    dao/
        Dao.java                     generic CRUD interface
        BookDao.java                 SQL for the books table
        MemberDao.java               SQL for the members table
        LoanDao.java                 SQL for the loans table, issuing and returning
    exception/
        ValidationException.java     wrong user input
        ItemNotAvailableException.java  item is already on loan
    ui/
        BookPane.java                Books tab
        MemberPane.java              Members tab
        LoanPane.java                Loans tab
        Alerts.java                  information, error and confirmation dialogs
sql/library_db.sql                   database schema and sample data
docs/
    uml/
        class-diagram.puml           UML class diagram (PlantUML source)
    screenshots/                     screenshots of the program
    test-cases.md                    manual test cases
lib/                                 MySQL connector and JavaFX SDK
.vscode/                             VS Code run settings
```

## Database

Database `library_db`, three tables:

| Table | Columns | Notes |
|-------|---------|-------|
| `books` | `book_id`, `type`, `title`, `author`, `year`, `available` | `type` is `BOOK` or `MAGAZINE` |
| `members` | `member_id`, `name`, `email` | |
| `loans` | `loan_id`, `book_id`, `member_id`, `loan_date`, `due_date`, `return_date` | `book_id` and `member_id` are foreign keys; `return_date` is empty while the item is not returned |

Sample data: 6 books, 3 magazines, 4 members and 9 loans (3 active, one of them overdue).
Loan dates are counted from the current date, so the overdue loan exists on any day
the script is run.

## UML class diagram

```mermaid
classDiagram
    direction TB

    namespace library {
        class LibraryApp {
            +start(Stage stage) void
            -canConnect() boolean
            +main(String[] args)$ void
        }
    }

    namespace model {
        class LibraryItem {
            <<abstract>>
            -int id
            -String title
            -String author
            -int year
            -boolean available
            #LibraryItem(int id, String title, String author, int year, boolean available)
            +getLoanDays()* int
            +getFinePerDay()* int
            +getType()* String
            +calculateFine(long daysLate) int
            +getId() int
            +getTitle() String
            +setTitle(String title) void
            +getAuthor() String
            +setAuthor(String author) void
            +getYear() int
            +setYear(int year) void
            +isAvailable() boolean
            +setAvailable(boolean available) void
            +toString() String
        }
        class Book {
            +String TYPE$
            +getLoanDays() int
            +getFinePerDay() int
            +getType() String
        }
        class Magazine {
            +String TYPE$
            +getLoanDays() int
            +getFinePerDay() int
            +getType() String
        }
        class ItemFactory {
            +create(String type, int id, String title, String author, int year, boolean available)$ LibraryItem
            +createNew(String type, String title, String author, int year)$ LibraryItem
        }
        class Member {
            -int id
            -String name
            -String email
            +Member(int id, String name, String email)
            +Member(String name, String email)
            +getId() int
            +getName() String
            +setName(String name) void
            +getEmail() String
            +setEmail(String email) void
            +toString() String
        }
        class Loan {
            -int id
            -int bookId
            -int memberId
            -LocalDate loanDate
            -LocalDate dueDate
            -LocalDate returnDate
            -String bookTitle
            -String memberName
            +getId() int
            +getBookId() int
            +getMemberId() int
            +getLoanDate() LocalDate
            +getDueDate() LocalDate
            +getReturnDate() LocalDate
            +setReturnDate(LocalDate returnDate) void
            +getBookTitle() String
            +setBookTitle(String bookTitle) void
            +getMemberName() String
            +setMemberName(String memberName) void
            +isReturned() boolean
            +isOverdue() boolean
        }
    }

    namespace dao {
        class Dao~T~ {
            <<interface>>
            +selectAll() List~T~
            +insert(T item) int
            +update(T item) int
            +delete(int id) int
            +exists(int id) boolean
        }
        class BookDao {
            +selectAll() List~LibraryItem~
            +insert(LibraryItem item) int
            +update(LibraryItem item) int
            +delete(int id) int
            +exists(int id) boolean
            -mapItem(ResultSet rs) LibraryItem
        }
        class MemberDao {
            +selectAll() List~Member~
            +search(String text) List~Member~
            +insert(Member member) int
            +update(Member member) int
            +delete(int id) int
            +exists(int id) boolean
            -mapMember(ResultSet rs) Member
        }
        class LoanDao {
            -String SELECT_ALL$
            +selectAll() List~Loan~
            +selectActive() List~Loan~
            +selectOverdue() List~Loan~
            +insert(Loan loan) int
            +update(Loan loan) int
            +delete(int id) int
            +exists(int id) boolean
            +issueLoan(int bookId, int memberId) LocalDate
            +returnLoan(int loanId) int
            -findItem(Connection con, int bookId) LibraryItem
            -memberExists(Connection con, int memberId) boolean
            -setAvailable(Connection con, int bookId, boolean available) void
            -mapLoan(ResultSet rs) Loan
            -mapItem(ResultSet rs, int bookId)$ LibraryItem
            -toLocalDate(Date date)$ LocalDate
            -toSqlDate(LocalDate date)$ Date
        }
    }

    namespace db {
        class DatabaseManager {
            -String DB_URL$
            -String USER$
            -String PASSWORD$
            +getConnection()$ Connection
        }
    }

    namespace exception {
        class ValidationException {
            +ValidationException(String message)
        }
        class ItemNotAvailableException {
            +ItemNotAvailableException(String title)
        }
    }

    namespace ui {
        class BookPane {
            -BookDao bookDao
            -TableView~LibraryItem~ table
            -TextField titleField
            -TextField authorField
            -TextField yearField
            -ChoiceBox~String~ typeBox
            +refresh() void
            -createTable() TableView~LibraryItem~
            -createForm() VBox
            -addBook() void
            -readItemFromForm() LibraryItem
            -deleteSelectedBook() void
            -clearForm() void
        }
        class MemberPane {
            -MemberDao memberDao
            -TableView~Member~ table
            -TextField searchField
            -TextField nameField
            -TextField emailField
            +refresh() void
            -createSearchBar() HBox
            -createTable() TableView~Member~
            -createForm() VBox
            -searchMembers() void
            -addMember() void
            -updateSelectedMember() void
            -readMemberFromForm(int id) Member
            -deleteSelectedMember() void
            -clearForm() void
        }
        class LoanPane {
            -String FILTER_ALL$
            -String FILTER_ACTIVE$
            -String FILTER_OVERDUE$
            -LoanDao loanDao
            -BookDao bookDao
            -MemberDao memberDao
            -TableView~Loan~ table
            -ChoiceBox~String~ filterBox
            -TextField searchField
            -ComboBox~LibraryItem~ itemBox
            -ComboBox~Member~ memberBox
            +refresh() void
            -createFilterBar() HBox
            -createTable() TableView~Loan~
            -createForm() VBox
            -keepPromptText(ComboBox~T~ box) void
            -loadLoans() void
            -filterBySearch(List~Loan~ loans) List~Loan~
            -loadChoices() void
            -issueItem() void
            -returnSelectedLoan() void
        }
        class Alerts {
            +showInfo(String message)$ void
            +showError(String message)$ void
            +confirm(String message)$ boolean
        }
    }

    class Application {
        <<JavaFX>>
    }
    class BorderPane {
        <<JavaFX>>
    }
    class Exception {
        <<Java>>
    }

    %% Inheritance
    LibraryItem <|-- Book
    LibraryItem <|-- Magazine
    Exception <|-- ValidationException
    Exception <|-- ItemNotAvailableException
    Application <|-- LibraryApp
    BorderPane <|-- BookPane
    BorderPane <|-- MemberPane
    BorderPane <|-- LoanPane

    %% Interface implementation
    Dao <|.. BookDao : T = LibraryItem
    Dao <|.. MemberDao : T = Member
    Dao <|.. LoanDao : T = Loan

    %% Composition: the main window owns the tabs
    LibraryApp *-- BookPane
    LibraryApp *-- MemberPane
    LibraryApp *-- LoanPane

    %% Associations: UI panes hold DAO objects
    BookPane --> BookDao
    MemberPane --> MemberDao
    LoanPane --> LoanDao
    LoanPane --> BookDao
    LoanPane --> MemberDao

    %% Associations between model classes (by ID)
    Loan "0..*" --> "1" LibraryItem : bookId
    Loan "0..*" --> "1" Member : memberId

    %% Dependencies
    ItemFactory ..> Book : creates
    ItemFactory ..> Magazine : creates
    BookDao ..> ItemFactory : uses
    LoanDao ..> ItemFactory : uses
    BookDao ..> DatabaseManager : uses
    MemberDao ..> DatabaseManager : uses
    LoanDao ..> DatabaseManager : uses
    LibraryApp ..> DatabaseManager : checks connection
    LoanDao ..> ValidationException : throws
    LoanDao ..> ItemNotAvailableException : throws
    BookPane ..> Alerts
    MemberPane ..> Alerts
    LoanPane ..> Alerts
    LibraryApp ..> Alerts
```

The same diagram as PlantUML source is in `docs/uml/class-diagram.puml`; a PNG can be made from it at https://www.plantuml.com/plantuml.

## OOP and design

- **Encapsulation**: all fields of the model classes are private and are accessed
  through getters and setters.
- **Inheritance**: `Book` and `Magazine` extend the abstract class `LibraryItem`.
  `ValidationException` and `ItemNotAvailableException` extend `Exception`.
- **Abstraction**: `LibraryItem` declares abstract methods `getLoanDays()`,
  `getFinePerDay()` and `getType()`. The interface `Dao<T>` declares the CRUD methods
  `selectAll`, `insert`, `update`, `delete`, `exists`.
- **Polymorphism**: `calculateFine()` is written once in `LibraryItem` and uses
  `getFinePerDay()`, which returns a different value for a book and a magazine.
  The due date of a loan uses `getLoanDays()` in the same way.
- **Factory pattern**: `ItemFactory` creates a `Book` or a `Magazine` from the `type`
  value stored in the database.
- **DAO pattern**: all SQL is in the `dao` package. The `ui` classes call DAO methods
  and never work with SQL directly.

## Error handling and data safety

- All queries use `PreparedStatement` with parameters, which protects against
  SQL injection.
- Connections, statements and result sets are closed automatically with
  try-with-resources.
- Issuing and returning a loan change two tables (`loans` and `books`). Both run in one
  transaction (`setAutoCommit(false)`, `commit()`, `rollback()`), so either both
  changes are saved or none.
- `ValidationException` and `ItemNotAvailableException` are caught in the UI and shown
  to the user in an error dialog. Foreign key errors (deleting a book or member with
  loans) are caught as `SQLIntegrityConstraintViolationException` and shown as a clear
  message.

## Testing

Manual test cases for every tab and for database errors are in
[docs/test-cases.md](docs/test-cases.md). Reset the database with `sql/library_db.sql`
before running them.

## Libraries

- JavaFX 25 (`javafx.controls`)
- MySQL Connector/J 5.1.49
- Java standard library: `java.sql` (JDBC), `java.time` (dates), `java.util` (collections),
  `java.util.stream` (filtering lists)

## References

- JavaFX documentation: https://openjfx.io/
- MySQL Connector/J documentation: https://dev.mysql.com/doc/connector-j/en/
- Oracle Java SE API documentation: https://docs.oracle.com/en/java/javase/25/docs/api/
  (`java.sql`, `java.time`, `java.util.stream`)
- Course materials: Lab10 (JavaFX), Lab11 (JDBC and MySQL)
