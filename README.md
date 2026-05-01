# E-Commerce Inventory & Order Management Backend

A backend system built with **plain Java** (no frameworks) for managing products, inventory, and orders.

---

## Tech Stack
- Java 21
- MySQL 8.0
- Java HttpServer (built-in)
- JDBC (built-in)

---

## Project Structure
```
src/
├── Main.java          → starts HTTP server on port 8080
├── DBConnection.java  → MySQL connection
├── ProductAPI.java    → product endpoints
├── OrderAPI.java      → order endpoint + stock logic
└── mysql-connector-j.jar
```

---

## Database Setup

```sql
CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    quantity INT,
    price DOUBLE
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT,
    quantity INT
);
```

---

## How to Run

**Compile:**
```bash
javac -cp .;mysql-connector-j.jar *.java
```

**Run:**
```bash
java -cp .;mysql-connector-j.jar Main
```

Server starts at: `http://localhost:8080`

---

## API Endpoints

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/products` | Get all products |
| POST | `/products` | Add a new product |

**POST /products** request body:
```
name=Laptop&quantity=10&price=999.99
```

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders` | Place an order |

**POST /orders** request body:
```
productId=1&quantity=2
```

---

## Core Business Logic

```java
if (available >= quantity) {
    // reduce stock
    UPDATE products SET quantity = quantity - ? WHERE id = ?
    // save order
    INSERT INTO orders (product_id, quantity) VALUES (?, ?)
} else {
    return "Out of stock. Available: " + available;
}
```

---

## Order Flow

1. User sends POST /orders with productId and quantity
2. Backend checks stock in DB
3. If stock available → reduce stock → save order → return success
4. If stock not available → return "Out of stock"
