# library-system

A small library management system for the console, written in plain Java 21.
It keeps track of books, members, loans and reservations, calculates late fees
and can save its catalogue to CSV files. No frameworks or external libraries
are used, only the Java standard library.

## Features

- **Catalogue** – add and remove books; adding a book that already exists adds more copies
- **ISBN validation** – real ISBN-10 and ISBN-13 checksum checks (hyphens and spaces are ignored)
- **Members** – register members with an individual limit on simultaneous loans
- **Loans** – borrow and return books with a 14-day loan period
- **Reservations** – queue up for a book that is out; returned copies are held for the first in line
- **Search** – find books by title, author or ISBN
- **Fines** – 5 kr per overdue day, capped at 200 kr per loan
- **Storage** – save and load books and members as CSV (loans are kept in memory)
- **Reports** – most borrowed books and overdue loans with current fines

## Build and run

Requires JDK 21 or later.

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out se.osman.librarysystem.LibraryApp
```

On first start the app loads a few sample books and members. Choose
**Save** in the menu to write `data/books.csv` and `data/members.csv`; the
next start loads them instead of the sample data.

### Project layout

```
src/main/java/se/osman/librarysystem/
  Book, Member, Loan            domain model
  IsbnValidator, FineCalculator rules
  Library                       core service (loans, reservations, search)
  CsvStorage, ReportGenerator   persistence and reports
  LibraryApp                    console menu
```

## Example usage

```
=== Library ===
 1. List books        2. Search books     3. Add book
 4. Remove book       5. Register member  6. Show member
 7. Borrow            8. Return           9. Reserve
10. Reports          11. Save             0. Exit
Choice: 7
Member id: M2
ISBN: 978-0-13-468599-1
Borrowed! Please return by 2027-01-09.

Choice: 10
Most borrowed books:
 1. Effective Java                      1 loan(s)

No overdue loans.
```

Searching accepts an ISBN in any format, or part of a title or author name:

```
Choice: 2
Search (title, author or ISBN): martin
  978-0-13-235088-4 - "Clean Code" by Robert C. Martin (2008) [3/3 available]
```

## Tests

The tests do not use JUnit. A tiny `Assert` helper and a `TestRunner` live in
`src/test/java`. Compile everything and run the runner; it exits with status 1
if any test fails, so it also works in CI.

```bash
javac -d out $(find src -name "*.java")
java -cp out se.osman.librarysystem.TestRunner
```

## License

MIT – feel free to use this project for learning.
