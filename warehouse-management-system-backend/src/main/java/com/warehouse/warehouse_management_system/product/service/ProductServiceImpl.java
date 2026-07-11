package com.warehouse.warehouse_management_system.product.service;

import com.warehouse.warehouse_management_system.category.dto.CategoryResponse;
import com.warehouse.warehouse_management_system.category.entity.Category;
import com.warehouse.warehouse_management_system.category.repository.CategoryRepository;
import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.product.dto.ProductPageResponse;
import com.warehouse.warehouse_management_system.product.dto.ProductRequest;
import com.warehouse.warehouse_management_system.product.dto.ProductResponse;
import com.warehouse.warehouse_management_system.product.entity.Product;
import com.warehouse.warehouse_management_system.product.repository.ProductRepository;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierResponse;
import com.warehouse.warehouse_management_system.supplier.entity.Supplier;
import com.warehouse.warehouse_management_system.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {
        if (productRepository.existsBySku(productRequest.getSku())) {
            throw new BadRequestException("Product with SKU " + productRequest.getSku() + " already exists");
        }

        Category category = categoryRepository.findById(productRequest.getCategoryId())
                .orElseThrow(() -> new BadRequestException("Category not found with id: " + productRequest.getCategoryId()));

        Supplier supplier = supplierRepository.findById(productRequest.getSupplierId())
                .orElseThrow(() -> new BadRequestException("Supplier not found with id: " + productRequest.getSupplierId()));

        Product product = Product.builder()
                .name(productRequest.getName())
                .sku(productRequest.getSku())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .quantity(productRequest.getQuantity())
                .category(category)
                .supplier(supplier)
                .build();

        Product savedProduct = productRepository.save(product);
        return mapToResponse(savedProduct);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Product not found with id: " + id));
        return mapToResponse(product);
    }

    @Override
    public ProductPageResponse getAllProducts(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Product> products = productRepository.findAll(pageable);
        return mapToPageResponse(products);
    }

    @Override
    public ProductPageResponse searchProducts(String query, int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Product> products = productRepository.searchProducts(query, pageable);
        return mapToPageResponse(products);
    }

    @Override
    public ProductResponse updateProduct(Long id, ProductRequest productRequest) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Product not found with id: " + id));

        if (!product.getSku().equals(productRequest.getSku()) && productRepository.existsBySku(productRequest.getSku())) {
            throw new BadRequestException("Product with SKU " + productRequest.getSku() + " already exists");
        }

        Category category = categoryRepository.findById(productRequest.getCategoryId())
                .orElseThrow(() -> new BadRequestException("Category not found with id: " + productRequest.getCategoryId()));

        Supplier supplier = supplierRepository.findById(productRequest.getSupplierId())
                .orElseThrow(() -> new BadRequestException("Supplier not found with id: " + productRequest.getSupplierId()));

        product.setName(productRequest.getName());
        product.setSku(productRequest.getSku());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setQuantity(productRequest.getQuantity());
        product.setCategory(category);
        product.setSupplier(supplier);

        Product updatedProduct = productRepository.save(product);
        return mapToResponse(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Product not found with id: " + id));
        productRepository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {
        CategoryResponse categoryResponse = CategoryResponse.builder()
                .id(product.getCategory().getId())
                .name(product.getCategory().getName())
                .description(product.getCategory().getDescription())
                .build();

        SupplierResponse supplierResponse = SupplierResponse.builder()
                .id(product.getSupplier().getId())
                .name(product.getSupplier().getName())
                .email(product.getSupplier().getEmail())
                .phone(product.getSupplier().getPhone())
                .address(product.getSupplier().getAddress())
                .build();

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .category(categoryResponse)
                .supplier(supplierResponse)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private ProductPageResponse mapToPageResponse(Page<Product> products) {
        ProductPageResponse response = new ProductPageResponse();
        response.setContent(products.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()));
        response.setPageNo(products.getNumber());
        response.setPageSize(products.getSize());
        response.setTotalElements(products.getTotalElements());
        response.setTotalPages(products.getTotalPages());
        response.setLast(products.isLast());
        return response;
    }
}
