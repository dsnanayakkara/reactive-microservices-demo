# Quick Reference Guide - Reactive Programming with Spring WebFlux

## 🎯 Reactive Types Cheatsheet

### Mono vs Flux

| Type | Description | Use Case | Example |
|------|-------------|----------|---------|
| `Mono<T>` | 0 or 1 element | Single result | `Mono<Product> findById(String id)` |
| `Flux<T>` | 0 to N elements | Multiple results | `Flux<Product> findAll()` |

### Creating Reactive Types

```java
// Mono
Mono<String> mono1 = Mono.just("Hello");
Mono<String> mono2 = Mono.empty();
Mono<String> mono3 = Mono.error(new RuntimeException("Error"));

// Flux
Flux<String> flux1 = Flux.just("A", "B", "C");
Flux<String> flux2 = Flux.fromIterable(Arrays.asList("A", "B", "C"));
Flux<String> flux3 = Flux.range(1, 10).map(String::valueOf);
Flux<String> flux4 = Flux.empty();
```

## 🔄 Common Operators

### Transformation

```java
// map - Transform each element
Mono<String> upperCase = Mono.just("hello").map(String::toUpperCase);

// flatMap - Transform to another Publisher
Mono<Product> product = orderService.getOrder(id)
    .flatMap(order -> productService.getProduct(order.getProductId()));

// flatMapMany - Mono to Flux
Flux<OrderItem> items = orderService.getOrder(id)
    .flatMapMany(order -> Flux.fromIterable(order.getItems()));
```

### Filtering

```java
// filter - Keep matching elements
Flux<Product> expensive = products.filter(p -> p.getPrice() > 1000);

// filterWhen - Async predicate
Flux<Product> inStock = products.filterWhen(p ->
    stockService.isAvailable(p.getId())
);
```

### Combining

```java
// zip - Combine multiple sources
Mono<OrderSummary> summary = Mono.zip(
    orderService.getOrder(id),
    customerService.getCustomer(customerId),
    (order, customer) -> new OrderSummary(order, customer)
);

// merge - Interleave multiple Flux
Flux<Product> all = Flux.merge(
    productsFromDb,
    productsFromCache
);

// concat - Sequential concatenation
Flux<Product> all = Flux.concat(
    productsFromDb,
    productsFromCache
);
```

### Error Handling

```java
// onErrorReturn - Fallback value
Mono<Product> product = productService.getProduct(id)
    .onErrorReturn(Product.getDefault());

// onErrorResume - Fallback publisher
Mono<Product> product = productService.getProduct(id)
    .onErrorResume(error -> productService.getFromCache(id));

// onErrorMap - Transform error
Mono<Product> product = productService.getProduct(id)
    .onErrorMap(e -> new ProductNotFoundException(id));

// doOnError - Side effect on error
Mono<Product> product = productService.getProduct(id)
    .doOnError(e -> log.error("Failed to get product", e));
```

### Timing

```java
// timeout - Fail if too slow
Mono<Product> product = productService.getProduct(id)
    .timeout(Duration.ofSeconds(5));

// delayElements - Delay each element
Flux<Product> delayed = products.delayElements(Duration.ofSeconds(1));

// retry - Retry on error
Mono<Product> product = productService.getProduct(id)
    .retry(3);

// retryWhen - Custom retry strategy
Mono<Product> product = productService.getProduct(id)
    .retryWhen(Retry.backoff(3, Duration.ofSeconds(2)));
```

## 🎮 Controller Patterns

### Basic Endpoints

```java
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    // GET - Single item
    @GetMapping("/{id}")
    public Mono<Product> getProduct(@PathVariable String id) {
        return productService.findById(id);
    }

    // GET - Multiple items
    @GetMapping
    public Flux<Product> getAllProducts() {
        return productService.findAll();
    }

    // POST - Create
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> createProduct(@RequestBody @Valid ProductRequest request) {
        return productService.create(request);
    }

    // PUT - Update
    @PutMapping("/{id}")
    public Mono<Product> updateProduct(
            @PathVariable String id,
            @RequestBody @Valid ProductRequest request) {
        return productService.update(id, request);
    }

    // DELETE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable String id) {
        return productService.delete(id);
    }
}
```

### Streaming Endpoint

```java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<Product> streamProducts() {
    return productService.findAll()
        .delayElements(Duration.ofSeconds(1));
}
```

### ResponseEntity Pattern

```java
@GetMapping("/{id}")
public Mono<ResponseEntity<Product>> getProduct(@PathVariable String id) {
    return productService.findById(id)
        .map(ResponseEntity::ok)
        .defaultIfEmpty(ResponseEntity.notFound().build());
}
```

## 💾 Repository Patterns

### Interface

```java
@Repository
public interface ProductRepository extends ReactiveMongoRepository<Product, String> {

    // Derived query methods
    Flux<Product> findByCategory(String category);

    Flux<Product> findByPriceGreaterThan(BigDecimal price);

    Mono<Product> findByName(String name);

    Flux<Product> findByNameContainingIgnoreCase(String name);

    // Custom queries
    @Query("{ 'category': ?0, 'price': { $lt: ?1 } }")
    Flux<Product> findByCategoryAndPriceLessThan(String category, BigDecimal price);
}
```

### Usage in Service

```java
@Service
@Slf4j
public class ProductService {

    @Autowired
    private ProductRepository repository;

    public Mono<Product> findById(String id) {
        return repository.findById(id)
            .switchIfEmpty(Mono.error(new ProductNotFoundException(id)));
    }

    public Flux<Product> findAll() {
        return repository.findAll();
    }

    public Mono<Product> create(ProductRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setCreatedAt(LocalDateTime.now());

        return repository.save(product);
    }

    public Mono<Product> update(String id, ProductRequest request) {
        return repository.findById(id)
            .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
            .flatMap(existing -> {
                existing.setName(request.getName());
                existing.setPrice(request.getPrice());
                existing.setUpdatedAt(LocalDateTime.now());
                return repository.save(existing);
            });
    }

    public Mono<Void> delete(String id) {
        return repository.findById(id)
            .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
            .flatMap(repository::delete);
    }
}
```

## 🌐 WebClient Patterns

### Configuration

```java
@Configuration
public class WebClientConfig {

    @Bean
    public WebClient productWebClient(
            @Value("${services.product.url}") String baseUrl) {
        return WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .build();
    }
}
```

### Usage

```java
@Service
@Slf4j
public class ProductClientService {

    @Autowired
    private WebClient productWebClient;

    // GET - Single item
    public Mono<Product> getProduct(String id) {
        return productWebClient.get()
            .uri("/api/products/{id}", id)
            .retrieve()
            .onStatus(HttpStatus.NOT_FOUND::equals,
                response -> Mono.error(new ProductNotFoundException(id)))
            .bodyToMono(Product.class)
            .timeout(Duration.ofSeconds(5))
            .doOnError(e -> log.error("Error fetching product {}", id, e))
            .onErrorResume(e -> Mono.empty());
    }

    // GET - Multiple items
    public Flux<Product> getAllProducts() {
        return productWebClient.get()
            .uri("/api/products")
            .retrieve()
            .bodyToFlux(Product.class);
    }

    // POST - Create
    public Mono<Product> createProduct(ProductRequest request) {
        return productWebClient.post()
            .uri("/api/products")
            .bodyValue(request)
            .retrieve()
            .bodyToMono(Product.class);
    }

    // GET with query params
    public Flux<Product> searchProducts(String category) {
        return productWebClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/api/products/search")
                .queryParam("category", category)
                .build())
            .retrieve()
            .bodyToFlux(Product.class);
    }
}
```

## 🛠️ Error Handling

### Global Exception Handler

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductNotFoundException ex) {
        log.error("Product not found: {}", ex.getMessage());

        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(
            MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(DefaultMessageSourceResolvable::getDefaultMessage)
            .collect(Collectors.joining(", "));

        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            message,
            LocalDateTime.now()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericError(Exception ex) {
        log.error("Unexpected error", ex);

        ErrorResponse error = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "An unexpected error occurred",
            LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

## ✅ Testing Patterns

### Unit Tests with StepVerifier

```java
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testFindById_Success() {
        String id = "123";
        Product product = new Product();
        product.setId(id);
        product.setName("Test Product");

        when(repository.findById(id)).thenReturn(Mono.just(product));

        StepVerifier.create(productService.findById(id))
            .expectNextMatches(p -> p.getId().equals(id))
            .verifyComplete();
    }

    @Test
    void testFindById_NotFound() {
        String id = "999";

        when(repository.findById(id)).thenReturn(Mono.empty());

        StepVerifier.create(productService.findById(id))
            .expectError(ProductNotFoundException.class)
            .verify();
    }

    @Test
    void testFindAll() {
        Product p1 = new Product();
        p1.setId("1");
        Product p2 = new Product();
        p2.setId("2");

        when(repository.findAll()).thenReturn(Flux.just(p1, p2));

        StepVerifier.create(productService.findAll())
            .expectNextCount(2)
            .verifyComplete();
    }
}
```

### Integration Tests with WebTestClient

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ProductControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ProductRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll().block();
    }

    @Test
    void testCreateProduct() {
        ProductRequest request = new ProductRequest();
        request.setName("Test Product");
        request.setPrice(BigDecimal.valueOf(99.99));

        webTestClient.post()
            .uri("/api/products")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated()
            .expectBody(Product.class)
            .value(product -> {
                assertNotNull(product.getId());
                assertEquals("Test Product", product.getName());
            });
    }

    @Test
    void testGetProduct_NotFound() {
        webTestClient.get()
            .uri("/api/products/999")
            .exchange()
            .expectStatus().isNotFound();
    }
}
```

## 🚫 Common Pitfalls to Avoid

### ❌ DON'T Block in Reactive Chains

```java
// BAD - Blocks the thread
public Mono<Product> getProduct(String id) {
    Product product = repository.findById(id).block(); // ❌
    return Mono.just(product);
}

// GOOD - Stay reactive
public Mono<Product> getProduct(String id) {
    return repository.findById(id); // ✅
}
```

### ❌ DON'T Subscribe in Service Layer

```java
// BAD
public void createProduct(Product product) {
    repository.save(product).subscribe(); // ❌
}

// GOOD
public Mono<Product> createProduct(Product product) {
    return repository.save(product); // ✅
}
```

### ❌ DON'T Mix Blocking and Non-blocking

```java
// BAD
public Mono<Order> createOrder(OrderRequest request) {
    List<Product> products = productRepository.findAll()
        .collectList()
        .block(); // ❌

    // Process products...
    return orderRepository.save(order);
}

// GOOD
public Mono<Order> createOrder(OrderRequest request) {
    return productRepository.findAll()
        .collectList()
        .flatMap(products -> {
            // Process products...
            return orderRepository.save(order);
        });
}
```

### ❌ DON'T Ignore Error Handling

```java
// BAD
public Mono<Product> getProduct(String id) {
    return repository.findById(id); // What if not found? ❌
}

// GOOD
public Mono<Product> getProduct(String id) {
    return repository.findById(id)
        .switchIfEmpty(Mono.error(new ProductNotFoundException(id))); // ✅
}
```

## 📝 Configuration Examples

### application.yml

```yaml
server:
  port: 8081

spring:
  application:
    name: product-service

  data:
    mongodb:
      host: ${MONGODB_HOST:localhost}
      port: ${MONGODB_PORT:27017}
      database: product-db
      auto-index-creation: true

  codec:
    max-in-memory-size: 10MB

logging:
  level:
    root: INFO
    com.demo: DEBUG
    org.springframework.data.mongodb: DEBUG

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### Maven Dependencies

```xml
<dependencies>
    <!-- Spring Boot WebFlux -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webflux</artifactId>
    </dependency>

    <!-- Reactive MongoDB -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-mongodb-reactive</artifactId>
    </dependency>

    <!-- Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>

    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <dependency>
        <groupId>io.projectreactor</groupId>
        <artifactId>reactor-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## 🎯 Best Practices

1. **Always return Mono/Flux** - Never block or subscribe in business logic
2. **Handle errors explicitly** - Use `onErrorResume`, `onErrorReturn`, `switchIfEmpty`
3. **Set timeouts** - Prevent hanging requests
4. **Use proper HTTP status codes** - 200, 201, 404, 400, 500
5. **Validate input** - Use `@Valid` and custom validators
6. **Log appropriately** - Use `doOnNext`, `doOnError` for side effects
7. **Test with StepVerifier** - Verify reactive streams properly
8. **Use WebClient for HTTP calls** - Never RestTemplate
9. **Configure backpressure** - Use operators like `buffer`, `onBackpressureBuffer`
10. **Keep it simple** - Don't over-engineer reactive chains

---

**Quick tip:** When in doubt, think "What would make this non-blocking?" 🚀
