package com.warehouse.warehouse_management_system.supplier.service;

import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierPageResponse;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierRequest;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierResponse;
import com.warehouse.warehouse_management_system.supplier.entity.Supplier;
import com.warehouse.warehouse_management_system.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;

    @Override
    public SupplierResponse createSupplier(SupplierRequest supplierRequest) {
        if (supplierRepository.existsByEmail(supplierRequest.getEmail())) {
            throw new BadRequestException("Supplier with email " + supplierRequest.getEmail() + " already exists");
        }
        if (supplierRepository.existsByName(supplierRequest.getName())) {
            throw new BadRequestException("Supplier with name " + supplierRequest.getName() + " already exists");
        }

        Supplier supplier = Supplier.builder()
                .name(supplierRequest.getName())
                .email(supplierRequest.getEmail())
                .phone(supplierRequest.getPhone())
                .address(supplierRequest.getAddress())
                .build();

        Supplier savedSupplier = supplierRepository.save(supplier);
        return mapToResponse(savedSupplier);
    }

    @Override
    public SupplierResponse getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Supplier not found with id: " + id));
        return mapToResponse(supplier);
    }

    @Override
    public SupplierPageResponse getAllSuppliers(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Supplier> suppliers = supplierRepository.findAll(pageable);
        return mapToPageResponse(suppliers);
    }

    @Override
    public SupplierPageResponse searchSuppliers(String query, int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Supplier> suppliers = supplierRepository.searchSuppliers(query, pageable);
        return mapToPageResponse(suppliers);
    }

    @Override
    public SupplierResponse updateSupplier(Long id, SupplierRequest supplierRequest) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Supplier not found with id: " + id));

        if (!supplier.getEmail().equals(supplierRequest.getEmail()) && supplierRepository.existsByEmail(supplierRequest.getEmail())) {
            throw new BadRequestException("Supplier with email " + supplierRequest.getEmail() + " already exists");
        }
        if (!supplier.getName().equals(supplierRequest.getName()) && supplierRepository.existsByName(supplierRequest.getName())) {
            throw new BadRequestException("Supplier with name " + supplierRequest.getName() + " already exists");
        }

        supplier.setName(supplierRequest.getName());
        supplier.setEmail(supplierRequest.getEmail());
        supplier.setPhone(supplierRequest.getPhone());
        supplier.setAddress(supplierRequest.getAddress());

        Supplier updatedSupplier = supplierRepository.save(supplier);
        return mapToResponse(updatedSupplier);
    }

    @Override
    public void deleteSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Supplier not found with id: " + id));
        supplierRepository.delete(supplier);
    }

    private SupplierResponse mapToResponse(Supplier supplier) {
        return SupplierResponse.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .email(supplier.getEmail())
                .phone(supplier.getPhone())
                .address(supplier.getAddress())
                .createdAt(supplier.getCreatedAt())
                .updatedAt(supplier.getUpdatedAt())
                .build();
    }

    private SupplierPageResponse mapToPageResponse(Page<Supplier> suppliers) {
        SupplierPageResponse response = new SupplierPageResponse();
        response.setContent(suppliers.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()));
        response.setPageNo(suppliers.getNumber());
        response.setPageSize(suppliers.getSize());
        response.setTotalElements(suppliers.getTotalElements());
        response.setTotalPages(suppliers.getTotalPages());
        response.setLast(suppliers.isLast());
        return response;
    }
}
