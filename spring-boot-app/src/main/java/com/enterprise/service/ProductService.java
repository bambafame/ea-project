package com.enterprise.service;

import com.enterprise.domain.Product;
import com.enterprise.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    private final ElkLoggingService elkLoggingService;
    
    public List<Product> getAllProducts() {
        return productRepository.findByActiveTrue();
    }
    
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
    
    public Product getProductByProductId(String productId) {
        return productRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    @Transactional
    public Product createProduct(Product product) {
        try {
            Product savedProduct = productRepository.save(product);
            
            // Log business event to ELK
            elkLoggingService.logBusinessEvent("product_created", Map.of(
                "product_id", savedProduct.getProductId(),
                "name", savedProduct.getName(),
                "category", savedProduct.getCategory(),
                "price", savedProduct.getPrice(),
                "stock_quantity", savedProduct.getStockQuantity()
            ));
            
            log.info("Product created successfully: Product ID: {}, Name: {}, Category: {}", 
                    savedProduct.getProductId(), savedProduct.getName(), savedProduct.getCategory());
            
            return savedProduct;
            
        } catch (Exception e) {
            log.error("Error creating product: {}", product.getName(), e);
            elkLoggingService.logError("PRODUCT_CREATION_ERROR", e.getMessage(), e);
            throw new RuntimeException("Failed to create product", e);
        }
    }
    
    @Transactional
    public Product updateProduct(Long id, Product productDetails) {
        try {
            Product product = getProductById(id);
            
            product.setName(productDetails.getName());
            product.setCategory(productDetails.getCategory());
            product.setPrice(productDetails.getPrice());
            product.setStockQuantity(productDetails.getStockQuantity());
            product.setDescription(productDetails.getDescription());
            product.setActive(productDetails.getActive());
            
            Product updatedProduct = productRepository.save(product);
            
            // Log business event to ELK
            elkLoggingService.logBusinessEvent("product_updated", Map.of(
                "product_id", updatedProduct.getProductId(),
                "name", updatedProduct.getName(),
                "category", updatedProduct.getCategory(),
                "price", updatedProduct.getPrice(),
                "stock_quantity", updatedProduct.getStockQuantity()
            ));
            
            log.info("Product updated successfully: Product ID: {}, Name: {}", 
                    updatedProduct.getProductId(), updatedProduct.getName());
            
            return updatedProduct;
            
        } catch (Exception e) {
            log.error("Error updating product with ID: {}", id, e);
            elkLoggingService.logError("PRODUCT_UPDATE_ERROR", e.getMessage(), e);
            throw new RuntimeException("Failed to update product", e);
        }
    }
    
    public void recordProductView(String productId) {
        try {
            Product product = getProductByProductId(productId);
            
            // Log business event to ELK
            elkLoggingService.logBusinessEvent("product_viewed", Map.of(
                "product_id", product.getProductId(),
                "name", product.getName(),
                "category", product.getCategory(),
                "price", product.getPrice()
            ));
            
        } catch (Exception e) {
            log.error("Error recording product view for product ID: {}", productId, e);
        }
    }
    
    public Map<String, Object> getProductAnalytics() {
        try {
            Map<String, Object> analytics = Map.of(
                "total_products", productRepository.count(),
                "products_by_category", productRepository.getProductCountByCategory(),
                "low_stock_products", productRepository.findLowStockProducts(10),
                "products_by_stock_level", productRepository.getProductsByStockLevel()
            );
            
            // Log analytics to ELK
            elkLoggingService.logBusinessEvent("analytics_generated", Map.of(
                "analytics_type", "product_analytics",
                "data", analytics
            ));
            
            return analytics;
            
        } catch (Exception e) {
            log.error("Error generating product analytics", e);
            elkLoggingService.logError("PRODUCT_ANALYTICS_ERROR", e.getMessage(), e);
            throw new RuntimeException("Failed to generate product analytics", e);
        }
    }
}
