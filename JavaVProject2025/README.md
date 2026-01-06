# Technical Documentation

## Table of Contents

1. [Introduction](#1-introduction)
2. [Endpoint Definitions](#2-endpoint-definitions)
   - ProductService
   - OrderService
   - Endpoint Details
3. [Business Logic](#3-business-logic)
   - Logic Description
   - Technical Decisions
4. [Database Definition](#4-database-definition)
   - Database Schema
   - Structure Justification
5. [Detailed Functionality](#5-detailed-functionality)
   - Application Workflow
   - Interaction Between Components

---

## 1. Introduction

This project is a simple stock and order management system built with **two Spring Boot microservices**:

- **ProductService**: manages products, categories and stock quantities.
- **OrderService**: manages customer orders and order lines.

The applications expose REST APIs.  
The goal is to **create / read / update / delete** (CRUD) products, categories and orders, and to **update product stock** when an order is created.

The communication between services is done with **REST API calls** (HTTP).

---

## 2. Endpoint Definitions

### <u>ProductService</u>

#### ProductController endpoints:

| URL                                   | Request Type | Functionality                 |
| ------------------------------------- | ------------ | ----------------------------- |
| `/api/products`                       | POST         | Create a product              |
| `/api/products`                       | GET          | Retrieve all products         |
| `/api/products/{id}`                  | GET          | Retrieve a product by ID      |
| `/api/products/{id}`                  | PUT          | Update a product              |
| `/api/products/{id}`                  | DELETE       | Delete a product              |
| `/api/products/{id}/decrease-stock`   | PUT          | Decrease product stock        |
| `/api/products/category/{categoryId}` | GET          | Retrieve products by category |

#### CategoryController endpoints:

| URL                    | Request Type | Functionality           |
| ---------------------- | ------------ | ----------------------- |
| `/api/categories`      | POST         | Create a category       |
| `/api/categories`      | GET          | Retrieve all categories |
| `/api/categories/{id}` | GET          | Retrieve category by ID |
| `/api/categories/{id}` | PUT          | Update a category       |
| `/api/categories/{id}` | DELETE       | Delete a category       |

---

### <u>OrderService</u>

#### OrderController endpoints:

| URL                | Request Type | Functionality           |
| ------------------ | ------------ | ----------------------- |
| `/api/orders`      | POST         | Create an order         |
| `/api/orders`      | GET          | Retrieve all orders     |
| `/api/orders/{id}` | GET          | Retrieve an order by ID |
| `/api/orders/{id}` | PUT          | Update an order         |
| `/api/orders/{id}` | DELETE       | Delete an order         |

#### OrderLineController endpoints:

| URL                           | Request Type | Functionality                 |
| ----------------------------- | ------------ | ----------------------------- |
| `/api/orders/{orderId}/lines` | POST         | Add an order line to an order |

## Endpoint Details

### ProductController

#### 2.1 `/api/products` (POST)

- **Description**: Creates a new product.
- **Request Type**: POST
- **Parameters**:
  - Request Body:

```json
{
  "name": "Laptop Lenovo",
  "description": "15 inch business laptop",
  "price": 799.99,
  "stock": 25,
  "categoryId": 1
}
```

- **Response**:

```json
{
  "id": 1,
  "name": "Laptop Lenovo",
  "description": "15 inch business laptop",
  "price": 799.99,
  "stock": 25,
  "categoryId": 1
}
```

#### 2.2 `/api/products` (GET)

- **Description**: Retrieves the list of all products.
- **Request Type**: GET
- **Parameters**: None
- **Response**:

```json
[
  {
    "id": 1,
    "name": "Laptop Lenovo",
    "description": "15 inch business laptop",
    "price": 799.99,
    "stock": 25,
    "categoryId": 1
  },
  {
    "id": 2,
    "name": "Samsung Galaxy S23",
    "description": "Flagship Android smartphone",
    "price": 999.99,
    "stock": 40,
    "categoryId": 2
  }
]
```

#### 2.3 `/api/products/{id}` (GET)

- **Description**: Retrieves a product by its unique identifier.
- **Request Type**: GET
- **Parameters**:
  - `id` (path): Unique identifier of the product.
- **Response**:

```json
{
  "id": 1,
  "name": "Laptop Lenovo",
  "description": "15 inch business laptop",
  "price": 799.99,
  "stock": 25,
  "categoryId": 1
}
```

#### 2.4 `/api/products/{id}` (PUT)

- **Description**: Updates an existing product by its unique identifier.
- **Request Type**: PUT
- **Parameters**:
  - `id` (path): Unique identifier of the product.
  - Request Body:

```json
{
  "name": "Laptop Lenovo Pro",
  "description": "Upgraded 15 inch business laptop",
  "price": 899.99,
  "stock": 30,
  "categoryId": 1
}
```

- **Response**:

```json
{
  "id": 1,
  "name": "Laptop Lenovo Pro",
  "description": "Upgraded 15 inch business laptop",
  "price": 899.99,
  "stock": 30,
  "categoryId": 1
}
```

#### 2.5 `/api/products/{id}` (DELETE)

- **Description**: Deletes a product by its unique identifier.
- **Request Type**: DELETE
- **Parameters**:
  - `id` (path): Unique identifier of the product.
- **Response**:  
  No content (204).

#### 2.6 `/api/products/{id}/decrease-stock` (PUT)

- **Description**: Decreases the stock of a product by a specified quantity.  
  This endpoint is typically called by the OrderService when an order is created.
- **Request Type**: PUT
- **Parameters**:
  - `id` (path): Unique identifier of the product.
  - `quantity` (query): Quantity to subtract from the product stock.
- **Example Request**:
  PUT /api/products/1/decrease-stock?quantity=3
- **Response**:
  No content (204).

#### 2.7 `/api/products/category/{categoryId}` (GET)

- **Description**: Retrieves all products that belong to a specific category.
- **Request Type**: GET
- **Parameters**:
  - `categoryId` (path): Unique identifier of the category.
- **Response**:

```json
[
  {
    "id": 1,
    "name": "Laptop Lenovo",
    "description": "15 inch business laptop",
    "price": 799.99,
    "stock": 25,
    "categoryId": 1
  },
  {
    "id": 3,
    "name": "HP Pavilion",
    "description": "14 inch ultrabook",
    "price": 649.99,
    "stock": 18,
    "categoryId": 1
  }
]
```

#### 2.8 `/api/categories` (POST)

- **Description**: Creates a new category.
- **Request Type**: POST
- **Parameters**:
  - Request Body:

```json
{
  "name": "Electronics",
  "description": "All electronic products"
}
```

- **Response**:

```json
{
  "id": 1,
  "name": "Electronics",
  "description": "All electronic products"
}
```

#### 2.9 `/api/categories` (GET)

- **Description**: Retrieves the list of all categories.
- **Request Type**: GET
- **Parameters**: None
- **Response**:

```json
[
  {
    "id": 1,
    "name": "Electronics",
    "description": "All electronic products"
  },
  {
    "id": 2,
    "name": "Home Appliances",
    "description": "Kitchen and household devices"
  }
]
```

#### 2.10 `/api/categories/{id}` (GET)

- **Description**: Retrieves a category by its unique identifier.
- **Request Type**: GET
- **Parameters**:
  - `id` (path): Unique identifier of the category.
- **Response**:

```json
{
  "id": 1,
  "name": "Electronics",
  "description": "All electronic products"
}
```

#### 2.11 `/api/categories/{id}` (PUT)

- **Description**: Updates an existing category by its unique identifier.
- **Request Type**: PUT
- **Parameters**:
  - `id` (path): Unique identifier of the category.
  - Request Body:

```json
{
  "name": "Electronics Updated",
  "description": "Updated description for electronics"
}
```

- **Response**:

```json
{
  "id": 1,
  "name": "Electronics Updated",
  "description": "Updated description for electronics"
}
```

#### 2.12 `/api/categories/{id}` (DELETE)

- **Description**: Deletes a category by its unique identifier.
- **Request Type**: DELETE
- **Parameters**:
  - `id` (path): Unique identifier of the category.
- **Response**:  
  No content (204).

#### 2.13 `/api/orders` (POST)

- **Description**: Creates a new order.
- **Request Type**: POST
- **Parameters**:
  - Request Body:

```json
{
  "customerId": 10,
  "orderLines": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 3,
      "quantity": 1
    }
  ]
}
```

- **Response**:

```json
{
  "id": 1,
  "customerId": 10,
  "orderLines": [
    {
      "id": 1,
      "productId": 1,
      "quantity": 2
    },
    {
      "id": 2,
      "productId": 3,
      "quantity": 1
    }
  ]
}
```

#### 2.14 `/api/orders` (GET)

- **Description**: Retrieves the list of all orders.
- **Request Type**: GET
- **Parameters**: None
- **Response**:

```json
[
  {
    "id": 1,
    "customerId": 10,
    "orderLines": [
      {
        "id": 1,
        "productId": 1,
        "quantity": 2
      },
      {
        "id": 2,
        "productId": 3,
        "quantity": 1
      }
    ]
  },
  {
    "id": 2,
    "customerId": 15,
    "orderLines": [
      {
        "id": 3,
        "productId": 2,
        "quantity": 4
      }
    ]
  }
]
```

#### 2.15 `/api/orders/{id}` (GET)

- **Description**: Retrieves an order by its unique identifier.
- **Request Type**: GET
- **Parameters**:
  - `id` (path): Unique identifier of the order.
- **Response**:

```json
{
  "id": 1,
  "customerId": 10,
  "orderLines": [
    {
      "id": 1,
      "productId": 1,
      "quantity": 2
    },
    {
      "id": 2,
      "productId": 3,
      "quantity": 1
    }
  ]
}
```

#### 2.16 `/api/orders/{id}` (PUT)

- **Description**: Updates an existing order by its unique identifier.
- **Request Type**: PUT
- **Parameters**:
  - `id` (path): Unique identifier of the order.
  - Request Body:

```json
{
  "customerId": 10,
  "orderLines": [
    {
      "productId": 1,
      "quantity": 3
    },
    {
      "productId": 2,
      "quantity": 1
    }
  ]
}
```

#### 2.17 `/api/orders/{id}` (DELETE)

- **Description**: Deletes an order by its unique identifier.
- **Request Type**: DELETE
- **Parameters**:
  - `id` (path): Unique identifier of the order.
- **Response**:  
  No content (204).

#### 2.18 `/api/orders/{orderId}/lines` (POST)

- **Description**: Adds a new order line to an existing order.
- **Request Type**: POST
- **Parameters**:
  - `orderId` (path): Unique identifier of the order to which the line will be added.
  - Request Body:

```json
{
  "productId": 3,
  "quantity": 2
}
```

- **Response**:

```json
{
  "id": 1,
  "productId": 3,
  "quantity": 2,
  "orderId": 1
}
```

## 3. Business Logic

### ProductService (ProductService)

- **Creating a Product**:  
  Validates the received data (name, price, stock, category) and maps the DTO to an entity.  
  The product is then saved in the database via the service and repository layers, and a `ProductDTO` is returned to the client.

- **Retrieving Products**:  
  Retrieves all products from the database, maps them to DTOs and returns them to the client.  
  The same logic is used to retrieve a specific product by its ID.

- **Updating a Product**:  
  Checks that the product exists, applies the modifications (name, description, price, stock, category), then saves the updated entity.  
  Returns an updated DTO to ensure the client always works with a stable representation.

- **Deleting a Product**:  
  Deletes a product by its ID after checking its existence.  
  This allows to keep the data model clean and avoid orphan entities.

- **Decreasing Stock**:  
  The `decreaseStock` method is used when an order is placed.  
  It checks that the product exists and that the stock is sufficient, then subtracts the requested quantity and saves the new stock value.  
  This ensures that no order can consume more stock than available.

- **Retrieving Products by Category**:  
  Filters products based on the category ID.  
  This allows the client to display products grouped by their category (e.g. “Electronics”, “Home Appliances”, etc.).

---

### CategoryService (ProductService)

- **Creating a Category**:  
  Creates a new category with a name and description.  
  The category is saved in the database and returned as a DTO.

- **Retrieving Categories**:  
  Retrieves all categories or a specific category by ID in order to structure the product catalog.

- **Updating a Category**:  
  Updates the name or description of an existing category while preserving its identifier.

- **Deleting a Category**:  
  Deletes a category by its ID.  
  This operation is typically done only if no product depends logically on this category (according to project rules).

---

### OrderService (OrderService)

- **Creating an Order**:  
  Receives an `OrderDTO` containing a customer identifier and a list of order lines (product + quantity).  
  The DTO is mapped to an `Order` entity and saved in the database via the DAO/repository.  
  For each order line, the service may call the ProductService (via REST) to decrease the stock of the corresponding product.  
  The created order is then returned as a DTO.

- **Retrieving Orders**:  
  Retrieves all orders or a specific order by ID.  
  Each order contains its list of order lines so that the client can display full details.

- **Updating an Order**:  
  Loads the existing order, updates the fields (e.g. customer, lines), then saves the result.  
  The returned DTO allows the client to see the updated state of the order.

- **Deleting an Order**:  
  Deletes an order by its ID.  
  Depending on the business rules, this may imply cancelling the reserved stock or simply removing the record.

---

### OrderLineService (OrderService)

- **Adding an Order Line**:  
  When a new order line is added to an existing order, the service checks that the order exists.  
  It then maps the DTO to an `OrderLine` entity, associates it with the order, saves it, and returns a DTO.  
  Optionally, the ProductService can be called to decrease the stock of the associated product.

- **(Optional in future)** Retrieving and Deleting Order Lines:  
  The architecture allows easily adding methods to retrieve all lines of an order or delete a specific line, while keeping the logic separated in its own service.

---

### Technical Decisions

- **Separation into Two Microservices**:  
  The project is divided into **ProductService** (management of products and categories) and **OrderService** (management of orders and order lines).  
  This separation follows a microservice-style architecture and makes each domain independent, easier to maintain and test.

- **Layered Architecture (Controller → Service → DAO/Repository)**:

  - **Controller**: exposes REST endpoints and handles HTTP requests/responses.
  - **Service**: contains business logic (validations, rules, calls to other services).
  - **DAO/Repository**: manages persistence via Spring Data JPA.  
    This structure improves readability, testability, and separation of concerns.

- **Use of DTOs**:  
  The application uses DTOs to separate internal entities from exposed data.  
  This avoids leaking database structure to clients and gives flexibility to change the internal model without breaking the API.

- **RESTful API & HTTP Status Codes**:  
  The API follows REST conventions (use of verbs GET/POST/PUT/DELETE and clear resource URLs).  
  HTTP response codes are used consistently (201 for creation, 200 for successful retrieval/update, 204 for deletions).

- **Stock Management via Service Call**:  
  The `decrease-stock` endpoint in ProductService is designed to be called by OrderService.  
  This ensures that stock is always synchronized when an order is created or modified.

## 4. Database Definition

### Database Schema

#### Table `category` (ProductService)

- `id`: BIGINT (PK)
- `name`: VARCHAR(100)
- `description`: VARCHAR(255)

#### Table `product` (ProductService)

- `id`: BIGINT (PK)
- `name`: VARCHAR(150)
- `description`: VARCHAR(255)
- `price`: DECIMAL(10,2)
- `stock`: INT
- `category_id`: BIGINT (FK to `category.id`)

---

#### Table `orders` (OrderService)

- `id`: BIGINT (PK)
- `customer_id`: BIGINT
- `order_date`: DATETIME (optional, if present in the project)

#### Table `order_line` (OrderService)

- `id`: BIGINT (PK)
- `order_id`: BIGINT (FK to `orders.id`)
- `product_id`: BIGINT (reference to ProductService product)
- `quantity`: INT

---

#### Relational schema (conceptual)

- One **category** can have **many products**  
  → `category (1) --- (N) product`

- One **order** can have **many order lines**  
  → `orders (1) --- (N) order_line`

- Each **order line** references a **product**  
  → `product (1) --- (N) order_line`

You can represent this in a diagram like:

![relational_schema](./relational_schema.png)

---

### Structure Justification

- The separation between `category` and `product` allows organizing the catalog logically.  
  A category groups similar products (e.g. “Electronics”, “Home Appliances”), which makes it easier to filter and display products on the client side.

- The one-to-many relationship between `category` and `product` reflects the real-life model:  
  one category contains several products, but each product belongs to a single category.

- The `orders` table represents the header of a customer order (who ordered, when, etc.), while `order_line` stores the individual items of the order.  
  This structure is standard in e-commerce and business applications.

- The one-to-many relationship between `orders` and `order_line` allows each order to contain several different products with different quantities.

- The `product_id` reference in `order_line` ensures that every line is always linked to an existing product.  
  This enforces **referential integrity** and prevents inconsistent data (e.g. lines referring to deleted products).

- Splitting the database logic into two services (ProductService and OrderService) follows a microservice-oriented approach:
  - Product-related entities (`product`, `category`) are isolated in **ProductService**.
  - Order-related entities (`orders`, `order_line`) are isolated in **OrderService**.  
    This makes each service more independent, easier to scale, and easier to evolve.

This documentation is designed to guide developers in understanding and extending the application.
