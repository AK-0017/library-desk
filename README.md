# LibraryDesk

A console app for a small library: add and search books, issue and return them, and charge late fines. Data is saved to a local file.

Needs Java 17+ and Maven.

```bash
mvn test
mvn package
java -cp target/classes librarydesk.Main
```

Rules: 14-day loans, 3 books per member, Rs 5 per late day.
