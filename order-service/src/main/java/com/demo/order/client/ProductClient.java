package com.demo.order.client;

import com.demo.order.dto.ProductResponse;
import com.demo.order.exception.ProductValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductClient {

    private final WebClient productWebClient;

    public Mono<ProductResponse> getProductById(String productId) {
        log.info("Fetching product from Product Service: {}", productId);

        return productWebClient.get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductResponse.class)
                .timeout(Duration.ofSeconds(5))
                .doOnSuccess(product -> log.info("Successfully fetched product: {}", product.getName()))
                .doOnError(error -> log.error("Error fetching product {}: {}", productId, error.getMessage()))
                .onErrorResume(error -> {
                    log.error("Failed to fetch product {}: {}", productId, error.getMessage());
                    return Mono.error(new ProductValidationException(
                            "Product with id " + productId + " not found or unavailable"
                    ));
                });
    }

    public Mono<Boolean> validateProductAvailability(String productId, Integer requestedQuantity) {
        return getProductById(productId)
                .map(product -> {
                    if (product.getStock() < requestedQuantity) {
                        log.warn("Insufficient stock for product {}: requested={}, available={}",
                                productId, requestedQuantity, product.getStock());
                        return false;
                    }
                    return true;
                })
                .onErrorReturn(false);
    }
}
