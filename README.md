# 📚 Library Management System

A simple **Spring Boot** web application that manages **books**, **borrowers**, and **book transactions** (borrow & return).  
This project demonstrates core CRUD operations and RESTful API design using Spring Boot and a relational database (e.g., Oracle, MySQL, or PostgreSQL).

---

## 🚀 Features

### 📖 Book Management
- Add, view, update, and delete books.
- Track book availability (borrowed or available).

### 👤 Borrower Management
- Register new borrowers.
- View and edit borrower information.
- Delete borrower records safely.

### 🔄 Book Transactions
- Borrow a book (creates a transaction record and marks the book as unavailable).
- Return a book (updates the transaction and restores availability).
- View all current and past transactions.

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-------------|
| **Backend** | Spring Boot (Java) |
| **Database** | PostgreSQL |
| **ORM** | Spring Data JPA / Hibernate |
| **Build Tool** | Maven |
| **API Style** | RESTful |
| **Language** | Java 17+ |

---

## ⚙️ Setup Instructions

### 1️⃣ Clone the repository
```bash
git clone https://github.com/zhichingteo/library.git
cd library
