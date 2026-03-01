# 🛒 Online Grocery Order Management

A RESTful API for managing online grocery orders, built with **Spring Boot** and **Java**.

---

## 📌 Overview

This project provides a robust backend API for an online grocery ordering platform. It handles product management, customer orders, and order lifecycle operations through clean RESTful endpoints.

---

## 🚀 Tech Stack

| Technology       | Details                        |
|------------------|--------------------------------|
| Language         | Java                           |
| Framework        | Spring Boot                    |
| Build Tool       | Maven (`pom.xml`)              |
| API Style        | RESTful                        |
| Database         | H2 / MySQL (Spring Data JPA)   |

---

## 📁 Project Structure

```
online-grocery-order-management/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/grocery/
│   │   │       ├── controller/    # REST Controllers
│   │   │       ├── service/       # Business Logic
│   │   │       ├── repository/    # Data Access Layer (JPA)
│   │   │       ├── model/         # Entity Classes
│   │   │       └── dto/           # Data Transfer Objects
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
├── pom.xml
└── .gitignore
```

---

## ⚙️ Prerequisites

- Java 11 or higher
- Maven 3.6+
- MySQL (optional — can use embedded H2 for development)

---

## 🛠️ Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/Himanshu-Badre/online-grocery-order-management.git
cd online-grocery-order-management
```

### 2. Configure the Database

Update `src/main/resources/application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/grocery_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

> For quick local testing, H2 in-memory database can be used by default.

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

The API will start at: `http://localhost:8080`

---

## 📡 API Endpoints

### Products

| Method | Endpoint              | Description           |
|--------|-----------------------|-----------------------|
| GET    | `/api/products`       | Get all products      |
| GET    | `/api/products/{id}`  | Get product by ID     |
| POST   | `/api/products`       | Add a new product     |
| PUT    | `/api/products/{id}`  | Update a product      |
| DELETE | `/api/products/{id}`  | Delete a product      |

### Orders

| Method | Endpoint            | Description           |
|--------|---------------------|-----------------------|
| GET    | `/api/orders`       | Get all orders        |
| GET    | `/api/orders/{id}`  | Get order by ID       |
| POST   | `/api/orders`       | Place a new order     |
| PUT    | `/api/orders/{id}`  | Update order status   |
| DELETE | `/api/orders/{id}`  | Cancel an order       |

### Customers

| Method | Endpoint               | Description             |
|--------|------------------------|-------------------------|
| GET    | `/api/customers`       | Get all customers       |
| GET    | `/api/customers/{id}`  | Get customer by ID      |
| POST   | `/api/customers`       | Register a new customer |
| PUT    | `/api/customers/{id}`  | Update customer info    |
| DELETE | `/api/customers/{id}`  | Delete a customer       |

---

## 📦 Sample Request — Place an Order

**POST** `/api/orders`

```json
{
  "customerId": 1,
  "items": [
    {
      "productId": 3,
      "quantity": 2
    },
    {
      "productId": 7,
      "quantity": 1
    }
  ]
}
```

**Response:**

```json
{
  "orderId": 101,
  "status": "PLACED",
  "totalAmount": 250.00,
  "createdAt": "2026-03-01T10:00:00"
}
```

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).

---

## 🙋‍♂️ Author

**Himanshu Badre**  
[GitHub Profile](https://github.com/Himanshu-Badre)
