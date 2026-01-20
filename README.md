# E-Commerce Spring Boot Application

A complete e-commerce REST API built with Spring Boot, featuring product management, shopping cart, order processing, and payment integration with webhook support.

## Features

- ✅ Product Management (CRUD operations)
- ✅ Shopping Cart with stock validation
- ✅ Order Processing with automatic stock management
- ✅ Payment Integration with webhook support
- ✅ H2 In-Memory Database (ready for MongoDB migration)
- ✅ Complete transaction management
- ✅ RESTful API design

## Tech Stack

- **Framework:** Spring Boot 4.0.1
- **Database:** H2 (in-memory) - ready for MongoDB migration
- **ORM:** Spring Data JPA
- **Build Tool:** Maven
- **Java Version:** 25

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven (or use included Maven wrapper)

### Running the Application

```bash
# Clone the repository (if applicable)
cd /home/razor/downloads/ecom

# Build and run
./mvnw spring-boot:run
```

The application will start on **http://localhost:8080**

### Access H2 Console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:ecomdb`
- Username: `sa`
- Password: (leave empty)

## API Endpoints

### Products

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create a new product |
| GET | `/api/products` | Get all products |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products/search?q={query}` | Search products |

### Cart

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/cart/add` | Add item to cart |
| GET | `/api/cart/{userId}` | Get user's cart |
| DELETE | `/api/cart/{userId}/clear` | Clear cart |

### Orders

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create order from cart |
| GET | `/api/orders/{orderId}` | Get order details |
| GET | `/api/orders/user/{userId}` | Get user's orders |

### Payments

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments/create` | Create payment |
| GET | `/api/payments/order/{orderId}` | Get payment by order |
| POST | `/api/webhooks/payment` | Payment webhook (for gateway) |

## Example Usage

### 1. Create a Product

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 50000.0,
    "stock": 10
  }'
```

### 2. Add to Cart

```bash
curl -X POST http://localhost:8080/api/cart/add \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "productId": "PRODUCT_ID",
    "quantity": 2
  }'
```

### 3. Create Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

### 4. Create Payment

```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORDER_ID",
    "amount": 100000.0
  }'
```

### 5. Simulate Payment Success (Webhook)

```bash
curl -X POST http://localhost:8080/api/webhooks/payment \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORDER_ID",
    "paymentId": "PAYMENT_ID",
    "status": "SUCCESS"
  }'
```

## Complete Purchase Flow

```
Create Product → Add to Cart → Create Order → Create Payment → Webhook → Order PAID
```

1. **Create Product** - Add products to catalog
2. **Add to Cart** - Add items with stock validation
3. **Create Order** - Converts cart to order, reduces stock, clears cart
4. **Create Payment** - Initiates payment (status: PENDING)
5. **Webhook Callback** - Updates payment and order status to SUCCESS/PAID

## Mock Payment Service (Optional)

For automatic webhook testing, set up the mock payment service that simulates payment processing with a 3-second delay.

See detailed instructions in the project documentation.

## Database Schema

### Tables

- `users` - User accounts
- `products` - Product catalog
- `cart_items` - Shopping cart items
- `orders` - Customer orders
- `order_items` - Order line items
- `payments` - Payment records

### Key Relationships

- `cart_items` → `products` (Many-to-One)
- `order_items` → `products` (Many-to-One)
- `payments` → `orders` (One-to-One)

## Configuration

### Database (H2)

```properties
spring.datasource.url=jdbc:h2:mem:ecomdb
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=update
```

### Migrating to MongoDB

When ready to switch to MongoDB:

1. Uncomment MongoDB dependency in `pom.xml`
2. Update `application.properties`:
   ```properties
   spring.data.mongodb.uri=mongodb://localhost:27017/ecomdb
   ```
3. Change entity annotations from JPA to Spring Data MongoDB
4. Update repositories to extend `MongoRepository`

## Project Structure

```
src/main/java/com/razor/ecom/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
├── model/           # Entity models
├── repository/      # Data access layer
├── service/         # Business logic
└── EcomApplication.java
```

## Testing

All endpoints have been manually tested and verified:

- ✅ Product CRUD operations
- ✅ Cart management with stock validation
- ✅ Order creation with stock reduction
- ✅ Payment processing with webhook
- ✅ Order status updates
- ✅ Database relationships

## Features Implemented

### Core Requirements

- [x] Product APIs (Create, List, Get by ID)
- [x] Cart APIs (Add, View, Clear)
- [x] Order APIs (Create from cart, Get details)
- [x] Payment APIs (Create, Webhook)
- [x] Stock Management
- [x] Order Status Updates

### Bonus Features

- [x] Product Search
- [x] Order History by User
- [x] Comprehensive error handling
- [x] Input validation
- [x] Transaction management

## Next Steps

1. **Set up Mock Payment Service** (optional) - For automatic webhook testing
2. **Test with Postman** - Import collection and test all endpoints
3. **Migrate to MongoDB** - When ready for production
4. **Add Authentication** - JWT-based user authentication
5. **Razorpay Integration** - Real payment gateway (+10 bonus points)

## Troubleshooting

### Application won't start

```bash
./mvnw clean install
./mvnw spring-boot:run
```

### Port 8080 already in use

Change port in `application.properties`:
```properties
server.port=8081
```

### H2 Console not accessible

Verify console is enabled:
```properties
spring.h2.console.enabled=true
```

## License

This project is for educational purposes.

## Author

Built as part of Spring Boot e-commerce assignment.
