# Inventory Management API

A RESTful API for managing product inventory with stock tracking and low stock alerts. Built with Spring Boot, Spring Data JPA, and PostgreSQL.

## Features

- ✅ Create new products with name, price, and quantity
- ✅ Retrieve all products or a specific product by ID
- ✅ Update product information (name, price, quantity)
- ✅ Delete products from inventory
- ✅ Low stock alert system (products with less than 5 units)
- ✅ Complete Swagger/OpenAPI documentation
- ✅ Comprehensive validation and error handling
- ✅ Unit, integration, and E2E tests

## Technology Stack

- **Java 21**
- **Spring Boot 3.5.6**
- **Spring Data JPA**
- **PostgreSQL** (Production database)
- **H2** (Test database)
- **Swagger/OpenAPI 3**
- **Lombok**
- **JUnit 5 & Mockito** (Testing)
- **Maven**

## Architecture

The application follows **Clean Architecture** and **MVC pattern** with clear separation of concerns:

```
src/main/java/com/project/inventorymanagement/
├── controller/         # REST Controllers (API layer)
├── service/           # Business logic (Service layer)
│   └── impl/         # Service implementations
├── repository/        # Data access layer
├── entity/           # JPA entities
├── dto/              # Data Transfer Objects
├── mapper/           # DTO-Entity mappers
├── exception/        # Custom exceptions and global exception handler
└── config/           # Configuration classes
```

## Prerequisites

Before running this application, ensure you have:

- **Java 21** or higher installed
- **Maven 3.6+** installed
- **PostgreSQL** installed and running
- **Git** (optional, for cloning)

## Database Setup

1. **Install PostgreSQL** (if not already installed)

2. **Create the database:**
   ```sql
   CREATE DATABASE inventory_db;
   ```

3. **Update database credentials** (if different from defaults):
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/inventory_db
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

## Installation & Running

### 1. Clone or Download the Project

```bash
git clone <repository-url>
cd InventoryManagement
```

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application will start on **http://localhost:8080**

## Testing the API

### Option 1: Swagger UI (Recommended)

Once the application is running, access the Swagger UI:

**http://localhost:8080/swagger-ui.html**

From here, you can:
- View all available endpoints
- See request/response schemas
- Test all API operations directly in your browser

### Option 2: Using cURL

#### Create a Product
```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Dell XPS 15",
    "price": 1299.99,
    "quantity": 10
  }'
```

#### Get All Products
```bash
curl -X GET http://localhost:8080/api/v1/products
```

#### Get Product by ID
```bash
curl -X GET http://localhost:8080/api/v1/products/1
```

#### Update a Product
```bash
curl -X PUT http://localhost:8080/api/v1/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Laptop",
    "price": 1199.99,
    "quantity": 8
  }'
```

#### Delete a Product
```bash
curl -X DELETE http://localhost:8080/api/v1/products/1
```

#### Get Low Stock Products
```bash
curl -X GET http://localhost:8080/api/v1/products/low-stock
```

### Option 3: Using Postman

1. Import the OpenAPI spec from: **http://localhost:8080/api-docs**
2. Create requests using the Postman GUI

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/products` | Create a new product |
| GET | `/api/v1/products` | Get all products |
| GET | `/api/v1/products/{id}` | Get product by ID |
| PUT | `/api/v1/products/{id}` | Update a product |
| DELETE | `/api/v1/products/{id}` | Delete a product |
| GET | `/api/v1/products/low-stock` | Get products with quantity < 5 |

## Request/Response Examples

### Create Product Request
```json
{
  "name": "Laptop Dell XPS 15",
  "price": 1299.99,
  "quantity": 10
}
```

### Product Response
```json
{
  "id": 1,
  "name": "Laptop Dell XPS 15",
  "price": 1299.99,
  "quantity": 10,
  "lowStock": false,
  "createdAt": "2025-10-04T05:46:43",
  "updatedAt": "2025-10-04T05:46:43"
}
```

### Error Response
```json
{
  "status": 404,
  "message": "Product with id 999 not found",
  "timestamp": "2025-10-04T05:46:43",
  "path": "/api/v1/products/999"
}
```

### Validation Error Response
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2025-10-04T05:46:43",
  "path": "/api/v1/products",
  "validationErrors": {
    "name": "Product name is required",
    "price": "Price must be greater than 0"
  }
}
```

## Running Tests

The project includes comprehensive tests:

### Run All Tests
```bash
mvn test
```

### Run Specific Test Classes

**Unit Tests (Service Layer):**
```bash
mvn test -Dtest=ProductServiceImplTest
```

**Integration Tests (Repository Layer):**
```bash
mvn test -Dtest=ProductRepositoryTest
```

**E2E Tests (Controller Layer):**
```bash
mvn test -Dtest=ProductControllerE2ETest
```

### Test Coverage

- **Unit Tests**: Service layer with Mockito mocks
- **Integration Tests**: Repository layer with H2 in-memory database
- **E2E Tests**: Full application context with MockMvc

## Validation Rules

### Create Product
- **name**: Required, 2-100 characters
- **price**: Required, must be > 0, max 8 integer digits and 2 decimal places
- **quantity**: Required, must be >= 0

### Update Product (all fields optional)
- **name**: If provided, 2-100 characters
- **price**: If provided, must be > 0
- **quantity**: If provided, must be >= 0

## Low Stock Alert

Products with **quantity < 5** are automatically flagged as low stock:
- `lowStock` field in response will be `true`
- Accessible via `/api/v1/products/low-stock` endpoint

## Design Principles

This project follows best practices:

- **SOLID Principles**: Single Responsibility, Open/Closed, Liskov Substitution, Interface Segregation, Dependency Inversion
- **DRY (Don't Repeat Yourself)**: Reusable components and mappers
- **KISS (Keep It Simple, Stupid)**: Clean, simple, and maintainable code
- **Clean Code**: Meaningful names, small functions, clear structure
- **Separation of Concerns**: Layered architecture with distinct responsibilities

## Project Structure Highlights

- **DTOs**: Separate request/response objects for API layer
- **Mappers**: Convert between DTOs and entities
- **Service Interfaces**: Enable loose coupling and testability
- **Global Exception Handling**: Consistent error responses
- **Comprehensive Validation**: Input validation with meaningful error messages
- **OpenAPI Documentation**: Auto-generated, interactive API docs

## Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running
- Verify database credentials in `application.properties`
- Check if the `inventory_db` database exists

### Port Already in Use
If port 8080 is already in use, change it in `application.properties`:
```properties
server.port=8081
```

### Tests Failing
- Ensure you're using Java 21
- Run `mvn clean install` to rebuild
- Check test database configuration in `application-test.properties`

## License

This project is licensed under the Apache License 2.0.

## Support

For issues or questions, please open an issue in the repository.

---

**Happy Coding! 🚀**
