# ERP API

The backend of a small company's management software, built with Spring Boot. It covers buying, selling, stock, invoices and accounting in one app.

**Live demo:** https://erp.207-11-163-143.sslip.io (the login is already filled in, and the account is read-only)

![The ERP's dashboard](docs/images/erp.png)

**The front end:** [erp-front (Angular)](https://github.com/bhiri-achraf/erp-front)

## What it does

- **Purchasing:** purchase orders, goods receipts, supplier bills and payments
- **Sales:** sales orders, deliveries, customer invoices, payments, credit notes, refunds and returns
- **Stock:** quantities per warehouse, every movement, and manual adjustments
- **Accounting:** chart of accounts, journal entries and trial balance
- **Company data:** products, taxes, customers, suppliers, departments and employees
- **Dashboard:** sales of the month, late invoices, bills to pay, orders to deliver and low stock

A sale goes through these steps, and each one is linked to the one before:

```
Sales order  ->  Delivery  ->  Invoice  ->  Payment
```

## Built with

Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, PostgreSQL 17, Flyway, Lombok, Docker

## How some parts work

- **The accounting is written automatically.** Each invoice, bill, payment, credit note and refund creates its own journal entry, and the debit must equal the credit.
- **Nothing is erased.** A wrong journal entry is not changed or deleted: a second entry reverses it. Stock movements are kept in the same way.
- **Document numbers have no gaps.** The next number (like `INV-2026-00005`) is taken in the same transaction as the document. If saving fails, the number is not lost.
- **The cost of a product is an average.** Each goods receipt updates it, using the quantity already in stock and the new price.
- **Two people can't break the same document.** Rows are locked while their amounts or quantities change.

## What I learned

- **Protecting the API with roles:** `@PreAuthorize("hasRole('ADMIN')")` on a route decides who can use it. A general rule in `SecurityConfig` also refuses every change from a read-only account, even if a route forgets its annotation.
- **Overriding a repository method:** I use `@Override` on `findAll` with `@EntityGraph`, so a list loads its linked data (like the category of each product) in the same query.
- **Special queries:** when a method name is not enough, I write the search myself with `@Query`, or build it from the chosen filters with `Specification`.

## Run it on your computer

You need Java 21, and Docker must be running: the app starts its own database.

1. Create a secret key for the login tokens:

   ```bash
   openssl rand -base64 32
   ```

2. Create a file named `.env` in the project folder, with your key in the first line:

   ```properties
   JWT_SECRET=paste-your-key-here
   # the read-only demo account and a sample company
   DEMO_ENABLED=true
   ```

3. Start the app (on Windows, use `mvnw.cmd`):

   ```bash
   ./mvnw spring-boot:run
   ```

Flyway creates the tables on the first start. The API runs on http://localhost:8084 and has no pages of its own. To use the app, start [erp-front](https://github.com/bhiri-achraf/erp-front) too, and log in with `demo@demo.com` / `demo1234`.

## Where things are

| Folder in `src/main/java/com/erp/erp` | What is inside |
|---|---|
| `purchase` | purchase orders, receipts, supplier bills and payments |
| `sales` | sales orders, deliveries, invoices, payments, credit notes, refunds, returns |
| `stock`, `warehouse` | quantities and movements |
| `accounting` | accounts, journal entries, trial balance |
| `product`, `units`, `taxrate`, `partner` | products, customers and suppliers |
| `department`, `employee` | the company's teams |
| `sequence` | document numbers |
| `dashboard` | the figures on the home page |
| `auth`, `user`, `refreshtoken` | login and accounts |
| `common`, `demo` | shared code and the sample company |

The database changes are in `src/main/resources/db/migration`.
