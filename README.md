# E-Commerce Order Management System

A full-stack e-commerce application built using Spring Boot, MySQL, Spring Security, JWT, and JavaScript. The application manages the complete shopping workflow from user registration to order delivery.

## Features

### User Module
- User registration and login
- Browse, search, and filter products
- Shopping cart management 
- Order placement and cancellation
- Cash on Delivery and simulated online payments
- Order history and status tracking

### Admin Module
- Admin dashboard
- Category and product management
- Inventory management
- Order shipping and delivery
- Payment management

### Security
- JWT-based authentication
- BCrypt password hashing
- Role-based authorization (USER and ADMIN)
- Resource ownership validation
- Environment-based credential configuration

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot |
| Frontend | HTML, CSS, JavaScript |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT |
| Build Tool | Maven |
| API Testing | Postman |
| Version Control | Git, GitHub |

## Application Architecture

The application follows a layered architecture:

- Controller — REST API endpoints
- Service — Business logic
- Repository — Database operations
- Entity — Database models
- DTO — Authentication request and response objects
- Security — Authentication and authorization
- Exception — Centralized exception handling

## Business Logic

- Product stock decreases when an order is placed.
- Stock is restored when an eligible order is cancelled.
- Orders follow controlled status transitions.
- Shipping requires a valid payment method and status.
- Users cannot access other customers' orders.
- Transaction management maintains consistency during order operations.

## Order Lifecycle

PLACED → SHIPPED → DELIVERED

Eligible placed orders can also transition to CANCELLED.

## Getting Started

### Prerequisites

- Java (compatible with the version specified in pom.xml)
- MySQL
- Maven or Maven Wrapper
- Git

### Installation

1. Clone the repository:

```bash
git clone https://github.com/Pradyun2004/ecommerce-order-management-system.git
cd ecommerce-order-management-system
```

2. Create a MySQL database:

```sql
CREATE DATABASE ecommerce;
```

3. Configure the following environment variables:

- `DB_USERNAME` — MySQL username
- `DB_PASSWORD` — MySQL password
- `JWT_SECRET` — Base64-encoded secret containing at least 32 random bytes

4. Run the application:

```bash
mvn spring-boot:run
```

5. Open the application:

http://localhost:8080

Newly registered accounts receive the USER role. An administrator account must be provisioned separately.

## Testing

Core application workflows were manually tested using Postman and the browser, including authentication, product management, cart operations, order placement, cancellation, payment validation, and access restrictions.

## Future Enhancements

- Product image management
- Mobile and email OTP verification
- Real payment gateway integration
- Refund processing
- Concurrent inventory protection
- Automated integration testing
- Production deployment

## Project Note

This project was developed for learning and demonstrating full-stack Java development skills. Online payments are simulated and do not involve real financial transactions.

## Author

**Namoju Pradyunchary**

Aspiring Java Backend Developer

GitHub: https://github.com/Pradyun2004



## Application Screenshots

### Login Page
![Login Page](screenshots/login.png)

### Registration Page
![Registration Page](screenshots/register.png)

### User Dashboard
![Products](screenshots/products.png)

### Shopping Cart
![Shopping Cart](screenshots/cart.png)

### Order History
![Orders](screenshots/orders.png)

### Admin Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)
