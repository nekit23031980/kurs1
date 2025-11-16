package com.agency.pl.controllers;

import com.agency.bll.dto.ServiceDTO;
import com.agency.bll.services.IServiceService;
import com.agency.pl.models.ApiResponse;
import com.agency.pl.models.ServiceRequest;
import com.agency.pl.models.ServiceResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    
    private final IServiceService serviceService;
    
    @Autowired
    public ServiceController(IServiceService serviceService) {
        this.serviceService = serviceService;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<ServiceResponse>> createService(@RequestBody ServiceRequest request) {
        ServiceDTO dto = mapRequestToDTO(request);
        ServiceDTO createdDTO = serviceService.createService(dto);
        ServiceResponse response = mapDTOToResponse(createdDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Service created successfully", response));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>> updateService(
            @PathVariable Long id, 
            @RequestBody ServiceRequest request) {
        ServiceDTO dto = mapRequestToDTO(request);
        dto.setId(id);
        ServiceDTO updatedDTO = serviceService.updateService(id, dto);
        ServiceResponse response = mapDTOToResponse(updatedDTO);
        
        return ResponseEntity.ok(ApiResponse.success("Service updated successfully", response));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable Long id) {
        serviceService.deleteService(id);
        return ResponseEntity.ok(ApiResponse.success("Service deleted successfully", null));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ServiceResponse>> getServiceById(@PathVariable Long id) {
        ServiceDTO dto = serviceService.getServiceById(id);
        ServiceResponse response = mapDTOToResponse(dto);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getAllServices(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean quickOrder,
            @RequestParam(required = false) Boolean discount,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) String search) {
        
        List<ServiceDTO> services;
        
        if (search != null && !search.trim().isEmpty()) {
            services = serviceService.searchServices(search);
        } else if (discount != null && discount) {
            services = serviceService.getServicesWithDiscount();
        } else if (quickOrder != null && quickOrder) {
            services = serviceService.getQuickOrderServices();
        } else if (typeId != null) {
            services = serviceService.getServicesByType(typeId);
        } else if (active != null && active) {
            services = serviceService.getActiveServices();
        } else {
            services = serviceService.getAllServices();
        }
        
        List<ServiceResponse> responses = services.stream()
            .map(this::mapDTOToResponse)
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResponse.success(responses));
    }
    
    private ServiceDTO mapRequestToDTO(ServiceRequest request) {
        ServiceDTO dto = new ServiceDTO();
        dto.setName(request.getName());
        dto.setDescription(request.getDescription());
        dto.setServiceTypeId(request.getServiceTypeId());
        dto.setBasePrice(request.getBasePrice());
        dto.setDiscount(request.getDiscount());
        dto.setIsQuickOrder(request.getIsQuickOrder());
        dto.setEstimatedDays(request.getEstimatedDays());
        dto.setIsActive(true);
        return dto;
    }
    
    private ServiceResponse mapDTOToResponse(ServiceDTO dto) {
        ServiceResponse response = new ServiceResponse();
        response.setId(dto.getId());
        response.setName(dto.getName());
        response.setDescription(dto.getDescription());
        response.setServiceTypeName(dto.getServiceTypeName());
        response.setBasePrice(dto.getBasePrice());
        response.setDiscount(dto.getDiscount());
        response.setFinalPrice(dto.getFinalPrice());
        response.setIsQuickOrder(dto.getIsQuickOrder());
        response.setEstimatedDays(dto.getEstimatedDays());
        response.setCreatedAt(dto.getCreatedAt());
        return response;
    }
}