# First REST API Spring – Task 2.A

## Description
A simple REST API built with Spring Boot that manages products. Uses HashMap as an in-memory database.

## Technologies
- Java 21
- Spring Boot 3.2.5
- Spring Web
- Maven

## How to run
1. Open project in IntelliJ IDEA
2. Run `FirstRestApiSpringApplication.java`
3. Application starts on port `8080`

## API Endpoint

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/v1/products` | Create a new product |

## Testing with Postman

### POST `/api/v1/products` – Create Product

**Request:**

POST http://localhost:8080/api/v1/products
Content-Type: application/json

{
"name": "First product"
}

## Screenshots

### POST Request & Response & Products
![POST request](screenshots/postrequest.png)

# Task 2.B – Swagger UI

### Description
Added Swagger UI for API visualization, testing, and documentation.

### Dependencies added to `pom.xml`
```xlm
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.5.0</version>
</dependency>
```
Testing with Swagger UI
Run FirstRestApiSpringApplication.java
Open browser → http://localhost:8080/swagger-ui/index.html
Edit request body:
{
"name": "Test Product"
}

Response (201 Created) appears

## Screenshots
### POST SwaggerUI work
![POST request](screenshots/swaggerui.png)
![POST request](screenshots/swaggerui-responses.png)

# Task 2.C – GET Endpoint

### Description
Added GET endpoint to retrieve a product by its ID.

### New endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/v1/products/{id}` | Get product by ID |

### Code added

#### ProductRepository.java – findById method
```java
public Optional<Product> findById(Long id) {
    return Optional.ofNullable(map.get(id));
}
```

#### ProductService.java – find method
```java
public ProductResponse find(Long id) {
    Product product = productRepository.findById(id).orElseThrow(RuntimeException::new);
    return productMapper.toProductResponse(product);
}
```

#### ProductController.java – GET endpoint
```java
@GetMapping("/{id}")
@Operation(summary = "Find product by id")
public ResponseEntity<ProductResponse> find(@PathVariable Long id) {
    ProductResponse productResponse = productService.find(id);
    return ResponseEntity.status(HttpStatus.OK).body(productResponse);
}
```

## Screenshots
### Post & Get in Postman
![POST request](screenshots/post-endpoint.png)
![POST request](screenshots/get-endpoint.png)

### Get in SwaggerUI
![POST request](screenshots/get-endpoint-swaggerui.png)

# Task 2.D – Exception Handling

### Description
Added custom exception handling for when a product is not found. Returns 404 status with meaningful error message instead of 500 Internal Server Error.

## New classes created

### ProductNotFoundException.java (support/exception)
```java
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) {
        super(String.format("Product with %d not found", id));
    }
}
```

### ProductExceptionSupplier.java (support/exception)
```java
public class ProductExceptionSupplier {
    public static Supplier<ProductNotFoundException> productNotFound(Long id) {
        return () -> new ProductNotFoundException(id);
    }
}
```

### ProductExceptionAdvisor.java (support)
```java
@ControllerAdvice
public class ProductExceptionAdvisor {
    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public ErrorMessageResponse productNotFound(Exception e) {
        return new ErrorMessageResponse(e.getLocalizedMessage());
    }
}
````

### ErrorMessageResponse.java (shared/api/response)
```java
public class ErrorMessageResponse {
    private final String message;
    public ErrorMessageResponse(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }
}
```

### Updated ProductService.java
```java
public ProductResponse find(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(ProductExceptionSupplier.productNotFound(id));
    return productMapper.toProductResponse(product);
}
```

## Screenshots
### Get not existing product
![POST request](screenshots/get-product999.png)

# Task 2.E – PUT Method

### Description
Added PUT endpoint to update existing products by ID.

### New endpoints

| Method | URL | Description |
|--------|-----|-------------|
| PUT | `/api/v1/products/{id}` | Update product by ID |

## New class created

### UpdateProductRequest.java (api/request)
```java
public class UpdateProductRequest extends ProductRequest {
    private final Long id;

    @JsonCreator
    public UpdateProductRequest(String name, Long id) {
        super(name);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
```

## Updated classes
### ProductMapper.java – new toProduct method
```java
public Product toProduct(Product product, UpdateProductRequest updateProductRequest) {
    product.setName(updateProductRequest.getName());
    return product;
}
```

### ProductRepository.java – updated setId method
```java
private Product setId(Product entity) {
    if (entity.getId() != null) {
        map.put(entity.getId(), entity);
    } else {
        entity.setId(counter);
        map.put(counter, entity);
        counter++;
    }
    return entity;
}
```

### ProductService.java – update method
```java
public ProductResponse update(Long id, UpdateProductRequest request) {
    Product product = productRepository.findById(id)
        .orElseThrow(ProductExceptionSupplier.productNotFound(id));
    Product updatedProduct = productMapper.toProduct(product, request);
    productRepository.save(updatedProduct);
    return productMapper.toProductResponse(updatedProduct);
}
```

### ProductController.java – PUT endpoint
```java
@PutMapping("/{id}")
@Operation(summary = "Update product")
public ResponseEntity<ProductResponse> update(@PathVariable Long id, @RequestBody UpdateProductRequest request) {
    ProductResponse productResponse = productService.update(id, request);
    return ResponseEntity.status(HttpStatus.OK).body(productResponse);
}
```

## Screenshots
### Update the product
![POST request](screenshots/put-product.png)
### Verify the update
![POST request](screenshots/get-product1.png)

# Task 2.F – GET ALL and DELETE endpoints

### Description
Added endpoints to retrieve all products and delete a product by ID.

### New endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/v1/products` | Get all products |
| DELETE | `/api/v1/products/{id}` | Delete product by ID |

## Code added

### ProductRepository.java – findAll and deleteById
```java
public List<Product> findAll() {
    return new ArrayList<>(map.values());
}

public void deleteById(Long id) {
    map.remove(id);
}
```

### ProductService.java – findAll and delete
```java
public List<ProductResponse> findAll() {
    return productRepository.findAll().stream()
        .map(productMapper::toProductResponse)
        .collect(Collectors.toList());
}

public void delete(Long id) {
    Product product = productRepository.findById(id)
        .orElseThrow(ProductExceptionSupplier.productNotFound(id));
    productRepository.deleteById(product.getId());
}
```

### ProductController.java – GET ALL and DELETE endpoints
```java
@GetMapping
@Operation(summary = "Find all products")
public ResponseEntity<List<ProductResponse>> findAll() {
    List<ProductResponse> productResponses = productService.findAll();
    return ResponseEntity.status(HttpStatus.OK).body(productResponses);
}

@DeleteMapping("/{id}")
@Operation(summary = "Delete product by id")
public ResponseEntity<Void> delete(@PathVariable Long id) {
    productService.delete(id);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
}
```

## Screenshots
### Create & Get all products
![POST request](screenshots/get-all.png)
### Delete a product
![POST request](screenshots/delete-product.png)
### Verify deletion
![POST request](screenshots/get-all-without2.png)

# Task 2.G – Adding Database

### Description
Replaced HashMap with real H2 database using Spring Data JPA and Hibernate.

### application.properties configuration
```
spring.h2.console.enabled=true
spring.h2.console.path=/console/
spring.datasource.url=jdbc:h2:mem:testdb
logging.level.org.hibernate.SQL=DEBUG
```

### Updated Product.java – JPA Entity
```java
@Entity(name = "products")
public class Product {
    @Id
    @GeneratedValue
    private Long id;
    private String name;

    public Product() { }
    public Product(String name) { this.name = name; }
}
```
### New ProductRepository.java – JPA Interface
```java
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
}
```

### The old HashMap version was renamed to OldProductRepository.java as backup.

### Testing the API with Real Database
#### Create product via POST → saved to H2
#### GET product by ID → retrieved from H2
#### UPDATE product → changed in H2
#### DELETE product → removed from H2
#### Application restart → database resets

## Screenshots
### H2 Console
![POST request](screenshots/database-console.png)

# Task 2.H – Final Tests

### Test Summary

All API endpoints were tested using Postman and Swagger UI. Database changes were verified in H2 Console.

| # | Endpoint | Method | Expected Status | Result |
|---|----------|--------|-----------------|--------|
| 1 | `/api/v1/products` | POST | 201 Created | ✅ Pass |
| 2 | `/api/v1/products` | GET | 200 OK | ✅ Pass |
| 3 | `/api/v1/products/{id}` | GET | 200 OK | ✅ Pass |
| 4 | `/api/v1/products/{id}` | GET | 404 Not Found | ✅ Pass |
| 5 | `/api/v1/products/{id}` | PUT | 200 OK | ✅ Pass |
| 6 | `/api/v1/products/{id}` | DELETE | 204 No Content | ✅ Pass |
| 7 | `/api/v1/products/{id}` | DELETE | 404 Not Found | ✅ Pass |


## All screenshots from previous tasks (2A through 2G) demonstrate the working functionality.
## This summarizes all tests without repeating previous screenshots.
### Task 2 Complete ✅

# All requirements for Task 2 (A through H) have been implemented and tested successfully.
