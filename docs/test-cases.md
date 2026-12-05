# Test Cases

Manual tests of the Library System. Before testing, reset the database by running
`sql/library_db.sql`, so the data matches the sample data.

Result: write **Pass** or **Fail** (with a short note) after running each test.

## Books

| ID  | Test | Steps | Expected result | Result |
|-----|------|-------|-----------------|--------|
| B1  | Show all items | Open the Books tab | 9 items: 6 books and 3 magazines | |
| B2  | Add a book | Title "Java: The Complete Reference", Author "Herbert Schildt", Year 2022, Type BOOK, click Add | "1 item added successfully.", new row with Available = true, Loan days = 14 | |
| B3  | Add a magazine | Fill the form with Type MAGAZINE, click Add | New row with Loan days = 7 | |
| B4  | Empty fields | Leave Title empty, click Add | Error "Title and author cannot be empty." | |
| B5  | Wrong year (text) | Year "abc", click Add | Error "Please enter a valid year." | |
| B6  | Wrong year (future) | Year 3000, click Add | Error "Year must be between 1000 and ..." | |
| B7  | Delete an item without loans | Add a new item, select it, Delete selected, OK | "Item deleted successfully.", row disappears | |
| B8  | Delete an item with loans | Select "Clean Code", Delete selected, OK | Error "Cannot delete ... this item has loans in the history." | |
| B9  | Delete without selection | Click Delete selected with no row selected | Error "Select an item in the table first." | |
| B10 | Cancel delete | Select an item, Delete selected, Cancel | Nothing is deleted | |

## Members

| ID  | Test | Steps | Expected result | Result |
|-----|------|-------|-----------------|--------|
| M1  | Show all members | Open the Members tab | 4 members | |
| M2  | Add a member | Name "Kamola Nazarova", Email "kamola@mail.uz", click Add | "1 member added successfully.", new row | |
| M3  | Add without email | Name only, click Add | Member added, email column empty | |
| M4  | Empty name | Leave Name empty, click Add | Error "Name cannot be empty." | |
| M5  | Wrong email | Email "kamola.mail.uz", click Add | Error "Please enter a valid email ..." | |
| M6  | Edit a member | Click a row, change the name, Update selected | "Member updated successfully.", new name in the table | |
| M7  | Search | Type "aziza", click Search | Only Aziza Karimova is shown | |
| M8  | Show all after search | Click Show all | All members are shown again | |
| M9  | Delete a member with loans | Select Aziza Karimova, Delete selected, OK | Error "Cannot delete ... this member has loans in the history." | |
| M10 | Delete a member without loans | Add a new member, select, Delete selected, OK | "Member deleted successfully." | |

## Loans

| ID  | Test | Steps | Expected result | Result |
|-----|------|-------|-----------------|--------|
| L1  | Show all loans | Open the Loans tab | 9 loans, "Effective Java" (Timur Rakhimov) row is red | |
| L2  | Filter active | Show: Active | 3 loans without a return date | |
| L3  | Filter overdue | Show: Overdue | 1 loan: Effective Java | |
| L4  | Search | Type "clean", click Search | Only Clean Code loans | |
| L5  | Only available items in the list | Open the Item drop-down | Clean Code, Effective Java, National Geographic are not in the list | |
| L6  | Issue a book | Item: The Pragmatic Programmer, Member: any, Issue | Message with due date = today + 14 days, new row in the table | |
| L7  | Issue a magazine | Item: Wired, Member: any, Issue | Due date = today + 7 days | |
| L8  | Issued item becomes unavailable | After L6 open the Books tab | The Pragmatic Programmer: Available = false | |
| L9  | Issue without choosing | Click Issue with empty drop-downs | Error "Choose an item and a member first." | |
| L10 | Return on time | Select Clean Code (Aziza Karimova, not returned), Return selected | "returned on time.", Returned = today | |
| L11 | Return late with fine | Select Effective Java (Timur Rakhimov), Return selected | "returned late. Fine: 6000 sum." (6 days x 1000) | |
| L12 | Return twice | Select a returned loan, Return selected | Error "This loan has already been returned." | |
| L13 | Returned item is available again | After L10 open the Books tab | Clean Code: Available = true | |

## Database errors

| ID  | Test | Steps | Expected result | Result |
|-----|------|-------|-----------------|--------|
| D1  | MySQL is not running | Stop MySQL, start the program | One error "Cannot connect to the database ...", program closes | |
| D2  | Wrong password | Wrong PASSWORD in DatabaseManager, start the program | Same error with "Access denied" in details | |
| D3  | Reset database | Run `sql/library_db.sql` again | All tables return to the sample data | |

Note: dates in the sample data are relative to the current date, so overdue loans and
fines (L1, L3, L11) are the same on any day the tests are run.
