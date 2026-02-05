# Employee CRUD Demo - Spring Boot Application

## Overview
A comprehensive Spring Boot application demonstrating CRUD operations using JPA, DAO pattern, and RESTful web services with a layered architecture.

## Project Structure

```
cruddemo/
├── entity/           # JPA Entity classes
├── dao/              # Data Access Object interfaces
├── dao/impl/        # DAO implementations
├── service/         # Business service interfaces
├── service/impl/    # Service implementations
├── rest/            # REST Controller
└── application.properties
```

## Architecture Layers

### 1. Entity Layer (`dev.jaqs.cruddemo.entity`)
- **Purpose**: Maps Java objects to database tables
- **Key Annotations**:
    - `@Entity`: Marks class as JPA entity
    - `@Table`: Specifies database table name
    - `@Id`: Marks primary key field
    - `@GeneratedValue`: Configures ID generation strategy
    - `@Column`: Maps field to table column

**Example Entity**:
```java
@Entity
@Table(name = "employee")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "first_name")
    private String firstName;
    // ... other fields and methods
}
```

### 2. DAO Layer (Data Access Object)
- **Pattern**: Implements Data Access Object pattern for database operations
- **Interface** (`EmployeeDAO`): Defines CRUD contract
- **Implementation** (`EmployeeDAOImpl`): Uses JPA EntityManager

**Key Features**:
- Uses standard JPA (Jakarta Persistence API) - vendor-agnostic
- `EntityManager` for all database operations
- `@Repository` annotation for Spring bean registration
- Constructor injection for dependency injection

**Example DAO Method**:
```java
@Override
public List<Employee> findAll() {
    TypedQuery<Employee> query = entityManager.createQuery(
        "SELECT e FROM Employee e", Employee.class);
    return query.getResultList();
}
```

### 3. Service Layer
- **Purpose**: Business logic layer with transaction management
- **Interface** (`EmployeeService`): Business contract
- **Implementation** (`EmployeeServiceImpl`): Delegates to DAO with transactions

**Key Features**:
- **`@Transactional` Annotation**: Applied at service layer for transaction management
    - Spring creates/manages transactions automatically
    - Applied on `save()` and `delete()` methods where data modification occurs
    - Ensures ACID properties for database operations
    - Default: REQUIRED propagation (joins existing or creates new transaction)

**Service with Transaction**:
```java
@Override
@Transactional
public Employee save(Employee employee) {
    return employeeDAO.save(employee);  // Transactional boundary
}
```

### 4. REST Controller Layer
- **Purpose**: Exposes RESTful API endpoints
- **Annotations**:
    - `@RestController`: Combines @Controller and @ResponseBody
    - `@RequestMapping`: Base URL mapping
    - HTTP method annotations: `@GetMapping`, `@PostMapping`, etc.
    - `@PathVariable`: Extracts path variables
    - `@RequestBody`: Binds JSON to Java objects

## REST API Endpoints

| Method | Endpoint | Description | Status Codes |
|--------|----------|-------------|--------------|
| GET | `/api/employees` | Get all employees | 200 OK |
| GET | `/api/employees/{id}` | Get employee by ID | 200 OK, 404* |
| POST | `/api/employees` | Create new employee | 200 OK |
| PUT | `/api/employees` | Update entire employee | 200 OK |
| PATCH | `/api/employees/{id}` | Partial update | 200 OK, 400* |
| DELETE | `/api/employees/{id}` | Delete employee | 200 OK, 404* |

*404 handled via RuntimeException

### Special Endpoint: PATCH with JsonMapper
The PATCH endpoint demonstrates partial updates using Jackson's `JsonMapper`:

```java
@PatchMapping("/{employeeId}")
public ResponseEntity<Employee> updateEmployeeId(
        @PathVariable Integer employeeId,
        @RequestBody Map<String, Object> patchPayload) {
    
    // Business logic validation
    if (patchPayload.containsKey("id")) {
        throw new RuntimeException("Employee id not allowed in request body");
    }
    
    // Partial update using JsonMapper
    Employee patchedEmployee = jsonMapper.updateValue(employee, patchPayload);
    
    return ResponseEntity.ok(employeeService.save(patchedEmployee));
}
```

**JsonMapper Features**:
- `updateValue()` merges JSON payload into existing object
- Only updates fields present in request body
- Preserves unchanged fields
- More flexible than manual field-by-field updates

## Database Configuration

**application.properties**:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_directory
spring.datasource.username=springstudent
spring.datasource.password=springstudent
```

**Expected Database Schema**:
```sql
CREATE TABLE employee (
    id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255)
);
```

## Key Patterns and Features

### 1. **DAO Pattern**
- Separates data access logic from business logic
- Provides abstraction over persistence mechanism
- Makes code testable and maintainable

### 2. **Layered Architecture**
- Clear separation of concerns
- Each layer has specific responsibility
- Promotes code reuse and testability

### 3. **Dependency Injection**
- Constructor injection preferred
- `@Autowired` on constructors
- Loose coupling between components

### 4. **Transaction Management**
- Declarative transactions with `@Transactional`
- Applied at service layer (business boundary)
- Automatic rollback on runtime exceptions

### 5. **RESTful Design**
- Proper HTTP method usage
- Resource-oriented URLs
- JSON request/response format
- Appropriate status codes

### 6. **Error Handling**
- Runtime exceptions for business errors
- Spring translates exceptions to HTTP status
- Consistent error responses

## Annotations Summary

| Annotation | Layer | Purpose |
|------------|-------|---------|
| `@Entity` | Entity | Marks JPA entity |
| `@Table` | Entity | Maps to database table |
| `@Id` | Entity | Primary key |
| `@GeneratedValue` | Entity | ID generation strategy |
| `@Column` | Entity | Field-column mapping |
| `@Repository` | DAO | Spring bean + exception translation |
| `@Service` | Service | Business logic bean |
| `@Transactional` | Service | Transaction management |
| `@RestController` | REST | Controller + response body |
| `@RequestMapping` | REST | URL mapping |
| `@Autowired` | All | Dependency injection |

## Sample Usage

### Create Employee:
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john@example.com"}'
```

### Partial Update (PATCH):
```bash
curl -X PATCH http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{"email":"new.email@example.com"}'  # Only updates email
```

## Design Decisions

1. **Service Layer Transactions**: Transactions managed at business layer for proper scope
2. **DAO with JPA**: Uses standard JPA instead of Spring Data JPA for educational purposes
3. **Manual PATCH**: Implements partial updates with JsonMapper for control
4. **Constructor Injection**: Preferred over field injection for testability
5. **RuntimeException**: Simple error handling for demo purposes

## Testing Considerations

- Service layer is transactionally aware
- DAO uses EntityManager for test isolation
- REST endpoints return proper ResponseEntity objects
- JsonMapper allows flexible partial updates

This application demonstrates proper Spring Boot architecture with clear separation of concerns, appropriate use of annotations, and implementation of common enterprise patterns.