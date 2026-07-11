package com.warehouse.warehouse_management_system.product.service;

import com.warehouse.warehouse_management_system.product.dto.ProductPageResponse;
import com.warehouse.warehouse_management_system.product.dto.ProductRequest;
import com.warehouse.warehouse_management_system.product.dto.ProductResponse;

public interface ProductService {
    ProductResponse createProduct(ProductRequest productRequest);
    ProductResponse getProductById(Long id);
    ProductPageResponse getAllProducts(int pageNo, int pageSize, String sortBy, String sortDir);
    ProductPageResponse searchProducts(String query, int pageNo, int pageSize, String sortBy, String sortDir);
    ProductResponse updateProduct(Long id, ProductRequest productRequest);
    void deleteProduct(Long id);
}
