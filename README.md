## Minimal E‑Commerce Backend (Spring Boot + MongoDB)

Backend for a simple e‑commerce flow with **products → cart → order → mock payment → webhook → order status update**.

### 1. Tech Stack
- **Language**: Java 21  
- **Framework**: Spring Boot 4.x  
- **Database**: MongoDB  
- **Build**: Maven  
- **Async / HTTP**: Spring WebMVC, `RestTemplate`, `@Async`

### 2. Running the Project
1. Start **MongoDB** locally (default `mongodb://localhost:27017`).
2. In the project root, run:
   ```bash
   mvn spring-boot:run
   ```
3. App will start on: `http://localhost:8080`

MongoDB is configured in `src/main/resources/application.yaml`:
- DB URI: `mongodb://localhost:27017/ecommerce`
- Mock payment:
  - `mock.payment.callbackDelayMs: 3000`
  - `mock.payment.webhookUrl: http://localhost:${server.port}/api/webhooks/payment`

### 3. Main Domain Model (ER Summary)
- `User` (`id`, `username`, `email`, `role`)
- `Product` (`id`, `name`, `description`, `price`, `stock`)
- `CartItem` (`id`, `userId`, `productId`, `quantity`)
- `Order` (`id`, `userId`, `totalAmount`, `status`, `createdAt`)
- `OrderItem` (`id`, `orderId`, `productId`, `quantity`, `price`)
- `Payment` (`id`, `orderId`, `amount`, `status`, `paymentId`, `createdAt`)

Statuses:
- `OrderStatus`: `CREATED`, `PAID`, `FAILED`, `CANCELLED`
- `PaymentStatus`: `PENDING`, `SUCCESS`, `FAILED`

### 4. Key APIs (Happy Path)

All responses are JSON. Validation errors return standard Spring error responses.

#### 4.1 Product APIs

- **Create Product**  
  `POST /api/products`

  Request:
  ```json
  {
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 50000.0,
    "stock": 10
  }
  ```

  Response:
  ```json
  {
    "id": "prodId",
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 50000.0,
    "stock": 10
  }
  ```

- **List Products**  
  `GET /api/products`

  Response:
  ```json
  [
    {
      "id": "prodId",
      "name": "Laptop",
      "description": "Gaming Laptop",
      "price": 50000.0,
      "stock": 10
    }
  ]
  ```

#### 4.2 Cart APIs

- **Add Item to Cart**  
  `POST /api/cart/add`

  Request:
  ```json
  {
    "userId": "user123",
    "productId": "prodLaptopId",
    "quantity": 2
  }
  ```

  Response:
  ```json
  {
    "id": "cartItemId",
    "userId": "user123",
    "productId": "prodLaptopId",
    "quantity": 2,
    "product": {
      "id": "prodLaptopId",
      "name": "Laptop",
      "price": 50000.0
    }
  }
  ```

- **Get Cart for User**  
  `GET /api/cart/{userId}`

  Response:
  ```json
  [
    {
      "id": "cartItemId",
      "userId": "user123",
      "productId": "prodLaptopId",
      "quantity": 2,
      "product": {
        "id": "prodLaptopId",
        "name": "Laptop",
        "price": 50000.0
      }
    }
  ]
  ```

- **Clear Cart**  
  `DELETE /api/cart/{userId}/clear`

  Response:
  ```json
  { "message": "Cart cleared successfully" }
  ```

#### 4.3 Order APIs

- **Create Order from Cart**  
  `POST /api/orders`

  Request:
  ```json
  {
    "userId": "user123"
  }
  ```

  Response:
  ```json
  {
    "id": "orderId",
    "userId": "user123",
    "totalAmount": 103000.0,
    "status": "CREATED",
    "items": [
      {
        "productId": "prodLaptopId",
        "quantity": 2,
        "price": 50000.0
      }
    ]
  }
  ```

- **Get Order Details**  
  `GET /api/orders/{orderId}`

  Response (after payment success):
  ```json
  {
    "id": "orderId",
    "userId": "user123",
    "totalAmount": 103000.0,
    "status": "PAID",
    "createdAt": "2024-01-01T10:00:00Z",
    "payment": {
      "id": "paymentDocId",
      "paymentId": "pay_mock_xxx",
      "status": "SUCCESS",
      "amount": 103000.0
    },
    "items": [
      {
        "productId": "prodLaptopId",
        "quantity": 2,
        "price": 50000.0
      }
    ]
  }
  ```

#### 4.4 Payment + Webhook (Mock Payment Service)

- **Create Payment**  
  `POST /api/payments/create`

  Request:
  ```json
  {
    "orderId": "orderId",
    "amount": 103000.0
  }
  ```

  Response:
  ```json
  {
    "paymentId": "pay_mock_xxx",
    "orderId": "orderId",
    "amount": 103000.0,
    "status": "PENDING"
  }
  ```

- **Webhook Endpoint (called automatically by mock)**  
  `POST /api/webhooks/payment`

  Payload (sent internally by `PaymentService` after delay):
  ```json
  {
    "orderId": "orderId",
    "paymentId": "pay_mock_xxx",
    "status": "SUCCESS"
  }
  ```

  Response:
  ```json
  {
    "id": "paymentDocId",
    "paymentId": "pay_mock_xxx",
    "status": "SUCCESS",
    "amount": 103000.0
  }
  ```

The webhook updates:
- `Payment.status` → `SUCCESS`
- `Order.status` → `PAID`

### 5. Suggested Postman Demo Flow (for Video)

1. **Create Products**
   - `POST /api/products` (Laptop, Mouse, etc.)  
   - Show returned product IDs.

2. **Add Items to Cart**
   - `POST /api/cart/add` for `userId = "user123"` with Laptop + Mouse.  
   - Show response with embedded product info.

3. **View Cart**
   - `GET /api/cart/user123`  
   - Show both items and verify quantities and prices.

4. **Create Order**
   - `POST /api/orders` with body `{ "userId": "user123" }`  
   - Show `status: "CREATED"` and `totalAmount`.  
   - Copy `orderId` for next step.

5. **Create Payment**
   - `POST /api/payments/create` with `orderId` and `amount` equal to `totalAmount`.  
   - Show `status: "PENDING"`.

6. **Wait ~3 seconds (Mock Gateway Callback)**
   - The system automatically calls `/api/webhooks/payment` internally.

7. **Get Order Details (Final Status)**
   - `GET /api/orders/{orderId}`  
   - Show:
     - `status: "PAID"`
     - `payment.status: "SUCCESS"`
     - `payment.amount` equals `totalAmount`
     - `items` list is correct.

This sequence demonstrates the full requirement: **product management, cart, order creation, payment initiation, webhook-based status update**. 

