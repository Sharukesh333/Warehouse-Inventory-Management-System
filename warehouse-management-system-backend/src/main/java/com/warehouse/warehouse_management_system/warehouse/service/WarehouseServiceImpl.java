package com.warehouse.warehouse_management_system.warehouse.service;

import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.warehouse.dto.WarehousePageResponse;
import com.warehouse.warehouse_management_system.warehouse.dto.WarehouseRequest;
import com.warehouse.warehouse_management_system.warehouse.dto.WarehouseResponse;
import com.warehouse.warehouse_management_system.warehouse.entity.Warehouse;
import com.warehouse.warehouse_management_system.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;

    @Override
    public WarehouseResponse createWarehouse(WarehouseRequest warehouseRequest) {
        if (warehouseRepository.existsByName(warehouseRequest.getName())) {
            throw new BadRequestException("Warehouse with name " + warehouseRequest.getName() + " already exists");
        }

        Warehouse warehouse = Warehouse.builder()
                .name(warehouseRequest.getName())
                .location(warehouseRequest.getLocation())
                .capacity(warehouseRequest.getCapacity())
                .managerName(warehouseRequest.getManagerName())
                .build();

        Warehouse savedWarehouse = warehouseRepository.save(warehouse);
        return mapToResponse(savedWarehouse);
    }

    @Override
    public WarehouseResponse getWarehouseById(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Warehouse not found with id: " + id));
        return mapToResponse(warehouse);
    }

    @Override
    public WarehousePageResponse getAllWarehouses(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Warehouse> warehouses = warehouseRepository.findAll(pageable);
        return mapToPageResponse(warehouses);
    }

    @Override
    public WarehousePageResponse searchWarehouses(String query, int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Warehouse> warehouses = warehouseRepository.searchWarehouses(query, pageable);
        return mapToPageResponse(warehouses);
    }

    @Override
    public WarehouseResponse updateWarehouse(Long id, WarehouseRequest warehouseRequest) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Warehouse not found with id: " + id));

        if (!warehouse.getName().equals(warehouseRequest.getName()) && warehouseRepository.existsByName(warehouseRequest.getName())) {
            throw new BadRequestException("Warehouse with name " + warehouseRequest.getName() + " already exists");
        }

        warehouse.setName(warehouseRequest.getName());
        warehouse.setLocation(warehouseRequest.getLocation());
        warehouse.setCapacity(warehouseRequest.getCapacity());
        warehouse.setManagerName(warehouseRequest.getManagerName());

        Warehouse updatedWarehouse = warehouseRepository.save(warehouse);
        return mapToResponse(updatedWarehouse);
    }

    @Override
    public void deleteWarehouse(Long id) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Warehouse not found with id: " + id));
        warehouseRepository.delete(warehouse);
    }

    private WarehouseResponse mapToResponse(Warehouse warehouse) {
        return WarehouseResponse.builder()
                .id(warehouse.getId())
                .name(warehouse.getName())
                .location(warehouse.getLocation())
                .capacity(warehouse.getCapacity())
                .managerName(warehouse.getManagerName())
                .createdAt(warehouse.getCreatedAt())
                .updatedAt(warehouse.getUpdatedAt())
                .build();
    }

    private WarehousePageResponse mapToPageResponse(Page<Warehouse> warehouses) {
        WarehousePageResponse response = new WarehousePageResponse();
        response.setContent(warehouses.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()));
        response.setPageNo(warehouses.getNumber());
        response.setPageSize(warehouses.getSize());
        response.setTotalElements(warehouses.getTotalElements());
        response.setTotalPages(warehouses.getTotalPages());
        response.setLast(warehouses.isLast());
        return response;
    }
}
