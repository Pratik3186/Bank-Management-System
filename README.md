# Bank Management System

A Java-based banking application built using Core Java, JDBC, and PostgreSQL to manage customers, bank accounts, and financial transactions.

## Features

- Customer registration and account management
- Deposit and withdrawal operations
- Fund transfers between bank accounts
- Account blocking and activation
- Transaction history management
- JDBC transaction management with COMMIT and ROLLBACK
- Concurrency control using SELECT FOR UPDATE
- Exception handling and input validation
- JUnit 5 integration testing

## Tech Stack

- **Language:** Java 21
- **Database:** PostgreSQL
- **Database Connectivity:** JDBC
- **Build Tool:** Maven
- **Testing:** JUnit 5
- **Architecture:** Repository and Service Layer

## Project Structure

```text
abc-bank-management-system/
├── src/
│   ├── main/
│   │   └── java/com/abcbank/
│   │       ├── config/
│   │       ├── enums/
│   │       ├── exception/
│   │       ├── interfaces/
│   │       ├── model/
│   │       ├── repository/
│   │       ├── service/
│   │       └── App.java
│   └── test/
│       └── java/com/abcbank/
├── pom.xml
├── .gitignore
└── README.md

## Setup and Installation

1. Clone the repository.
2. Create a PostgreSQL database named `abc_bank`.
3. Configure the database tables using the project SQL schema.
4. Set database environment variables:

```bash
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
```

5. Build and test:

```bash
mvn clean test
```

6. Run the application:

```bash
mvn exec:java -Dexec.mainClass="com.abcbank.App"
```

## Testing

Run the test suite:

```bash
mvn clean test
```

## Author

Pratik Kumar