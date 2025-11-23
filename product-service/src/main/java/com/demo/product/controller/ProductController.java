package com.demo.product.controller;

import com.demo.product.dto.ProductRequest;
import com.demo.product.dto.ProductResponse;
import com.demo.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        log.info("REST request to create product: {}", request.getName());
        return productService.createProduct(request);
    }

    @GetMapping("/{id}")
    public Mono<ProductResponse> getProductById(@PathVariable String id) {
        log.info("REST request to get product: {}", id);
        return productService.getProductById(id);
    }

    @GetMapping
    public Flux<ProductResponse> getAllProducts() {
        log.info("REST request to get all products");
        return productService.getAllProducts();
    }

    @GetMapping("/category/{category}")
    public Flux<ProductResponse> getProductsByCategory(@PathVariable String category) {
        log.info("REST request to get products by category: {}", category);
        return productService.getProductsByCategory(category);
    }

    @GetMapping("/search")
    public Flux<ProductResponse> searchProducts(@RequestParam String name) {
        log.info("REST request to search products by name: {}", name);
        return productService.searchProductsByName(name);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ProductResponse> streamProducts() {
        log.info("REST request to stream all products");
        return productService.getAllProducts()
                .delayElements(Duration.ofSeconds(1));
    }

    @PutMapping("/{id}")
    public Mono<ProductResponse> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest request) {
        log.info("REST request to update product: {}", id);
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable String id) {
        log.info("REST request to delete product: {}", id);
        return productService.deleteProduct(id);
    }
}
