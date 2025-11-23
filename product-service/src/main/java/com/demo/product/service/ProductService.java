package com.demo.product.service;

import com.demo.product.dto.ProductRequest;
import com.demo.product.dto.ProductResponse;
import com.demo.product.exception.ProductNotFoundException;
import com.demo.product.model.Product;
import com.demo.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    public Mono<ProductResponse> createProduct(ProductRequest request) {
        log.info("Creating product: {}", request.getName());

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setStock(request.getStock());
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        return productRepository.save(product)
                .doOnSuccess(p -> log.info("Product created with id: {}", p.getId()))
                .map(this::mapToResponse);
    }

    public Mono<ProductResponse> getProductById(String id) {
        log.info("Fetching product with id: {}", id);

        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .map(this::mapToResponse);
    }

    public Flux<ProductResponse> getAllProducts() {
        log.info("Fetching all products");

        return productRepository.findAll()
                .map(this::mapToResponse);
    }

    public Flux<ProductResponse> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);

        return productRepository.findByCategory(category)
                .map(this::mapToResponse);
    }

    public Flux<ProductResponse> searchProductsByName(String name) {
        log.info("Searching products by name: {}", name);

        return productRepository.findByNameContainingIgnoreCase(name)
                .map(this::mapToResponse);
    }

    public Mono<ProductResponse> updateProduct(String id, ProductRequest request) {
        log.info("Updating product with id: {}", id);

        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(existingProduct -> {
                    existingProduct.setName(request.getName());
                    existingProduct.setDescription(request.getDescription());
                    existingProduct.setPrice(request.getPrice());
                    existingProduct.setCategory(request.getCategory());
                    existingProduct.setStock(request.getStock());
                    existingProduct.setUpdatedAt(LocalDateTime.now());

                    return productRepository.save(existingProduct);
                })
                .doOnSuccess(p -> log.info("Product updated: {}", p.getId()))
                .map(this::mapToResponse);
    }

    public Mono<Void> deleteProduct(String id) {
        log.info("Deleting product with id: {}", id);

        return productRepository.findById(id)
                .switchIfEmpty(Mono.error(new ProductNotFoundException(id)))
                .flatMap(productRepository::delete)
                .doOnSuccess(v -> log.info("Product deleted: {}", id));
    }

    private ProductResponse mapToResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .stock(product.getStock())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
