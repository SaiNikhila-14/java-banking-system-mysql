
# 🏦 SQL Banking System (Java + JDBC + MySQL)

## 📌 Project Overview

This is a **console-based Banking System** built using **Java and JDBC**, designed to demonstrate core database operations such as account creation, deposits, withdrawals, and transaction tracking using **MySQL**.

The application follows a **menu-driven approach** and ensures data integrity using relational database constraints and transaction logging.

---

## 🚀 Features

* Create a new bank account with validation
* Deposit money into an account
* Withdraw money with insufficient balance checks
* Check account balance
* Maintain a **transaction history table**
* Secure database access using **Prepared Statements**
* Externalized database configuration using `config.properties`

---

## 🛠️ Technologies Used

* **Java (Core Java)**
* **JDBC (Java Database Connectivity)**
* **MySQL**
* **SQL**
* **Properties File for Configuration**

---

## 🗄️ Database Schema

### `accounts` Table

| Column  | Type          | Description                  |
| ------- | ------------- | ---------------------------- |
| id      | VARCHAR(11)   | Primary Key (Account Number) |
| name    | VARCHAR(100)  | Account Holder Name          |
| balance | DECIMAL(15,2) | Current Balance              |

### `transactions` Table

| Column        | Type          | Description                  |
| ------------- | ------------- | ---------------------------- |
| tx_id         | BIGINT        | Primary Key (Auto Increment) |
| account_id    | VARCHAR(11)   | Foreign Key → accounts(id)   |
| tx_type       | ENUM          | DEPOSIT / WITHDRAW           |
| amount        | DECIMAL(15,2) | Transaction Amount           |
| balance_after | DECIMAL(15,2) | Balance After Transaction    |
| tx_time       | DATETIME      | Timestamp                    |
| description   | VARCHAR(255)  | Transaction Description      |

---

## ⚙️ Configuration

Create a file named **`config.properties`** inside the `src` directory:

```properties
db.url=jdbc:mysql://localhost:3306/banking_db
db.user=your_mysql_username
db.password=your_mysql_password
```

Make sure:

* MySQL server is running
* Database `banking_db` exists

---

## ▶️ How to Run

1. Clone the repository
2. Add MySQL Connector/J to your classpath
3. Configure `config.properties`
4. Compile and run:

```bash
javac BankingApp.java
java BankingApp
```

---

## 📋 Application Menu

```
--- SQL BANKING SYSTEM ---
1. Create Account
2. Deposit
3. Withdraw
4. Check Balance
5. Exit
```

---

## 🔒 Validation & Safety

* Account number must be **exactly 11 digits**
* Withdrawal blocked if balance is insufficient
* SQL Injection prevented using **PreparedStatement**
* Foreign key constraint ensures transaction integrity

---
