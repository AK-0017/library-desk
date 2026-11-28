# How it works

- `Book` and `Loan` are records. `Book` validates itself.
- `Library` holds all the rules and takes a `Clock`, so tests can pretend any date.
- `Storage` handles files. `Main` handles typing and printing.

## Try changing
- Give each member an ID instead of using names.
- Add reservations for books with no free copy.
- Replace the file storage with a database.
