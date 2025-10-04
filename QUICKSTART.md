# Quick Start Guide

## 🚀 Get Started in 3 Steps

### 1. Setup PostgreSQL Database

```sql
CREATE DATABASE inventory_db;
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

### 3. Open Swagger UI

Navigate to: **http://localhost:8080/swagger-ui.html**

---

## 📝 Test the API in 30 Seconds

### Using Swagger UI:

1. Click on **POST /api/v1/products**
2. Click **"Try it out"**
3. Use this example:
   ```json
   {
     "name": "Laptop",
     "price": 1299.99,
     "quantity": 10
   }
   ```
4. Click **Execute**

### View Your Product:

1. Click on **GET /api/v1/products**
2. Click **"Try it out"**
3. Click **Execute**

### Check Low Stock:

1. Create a product with `quantity: 3`
2. Click on **GET /api/v1/products/low-stock**
3. Click **Execute** - You'll see products with quantity < 5

---

## 🧪 Run All Tests

```bash
mvn test
```

Expected: **All tests pass ✅**

---

## 📊 API Endpoints Summary

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/products` | POST | Create product |
| `/api/v1/products` | GET | List all products |
| `/api/v1/products/{id}` | GET | Get product by ID |
| `/api/v1/products/{id}` | PUT | Update product |
| `/api/v1/products/{id}` | DELETE | Delete product |
| `/api/v1/products/low-stock` | GET | Get low stock items |

---

## 🔧 Need Help?

See the full [README.md](README.md) for detailed documentation.
