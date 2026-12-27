# Mini Core Banking System

A simple banking application built using Java and Spring Boot.

The project allows users to manage customers and bank accounts, perform money transactions, and view transaction history.

## Features

- Create, update, view, and delete customers.
- Open and manage bank accounts.
- Deposit and withdraw money.
- Transfer money between accounts.
- View account balances and transaction history.
- Search transactions by account number.
- Export transaction history to CSV.
- Basic web interface.

## Technologies

- Java 21
- Spring Boot
- Spring JDBC (JdbcTemplate)
- PostgreSQL
- Maven
- JUnit 5 and Mockito
- HTML, CSS, and JavaScript

## Project Structure

The project follows a simple layered structure:

- **Controller:** Handles API requests.
- **Service:** Contains business logic.
- **Repository:** Handles database operations.
- **Model:** Contains the main application objects.
- **DTO:** Handles request and response data.
- **Exception:** Handles application errors.

## Database

The application uses PostgreSQL with three main tables:

- Customers
- Accounts
- Transactions

The database includes primary keys, foreign keys, unique constraints, check constraints, and indexes.

SQL scripts are available in the `database` folder.

## How to Run

**Requirements:**
- Java 21
- Maven
- PostgreSQL

**Steps:**

1. Create the database and tables using the SQL scripts in the `database` folder.
2. Configure the database connection using environment variables:

```powershell
$env:DB_PASSWORD = "your_password"
```

3. Start the application:

```bash
mvn spring-boot:run
```

4. Open the application:

```text
http://localhost:8080
```

The default database URL is:

```text
jdbc:postgresql://localhost:5432/minibank
```

You can also configure `DB_URL` and `DB_USERNAME` if needed.

## API Testing

A Postman collection is included in the `postman` folder.

Import the collection into Postman after starting the application to test the available endpoints.

## Running Tests

Run the tests using:

```bash
mvn test
```

Some database integration tests require a separate test database named `minibank_test`.
