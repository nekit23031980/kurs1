package com.agency.bll.mapping;

import com.agency.bll.dto.ServiceDTO;
import com.agency.dal.entities.Service;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ServiceMapper {
    
    public ServiceDTO toDTO(Service entity) {
        if (entity == null) return null;
        
        ServiceDTO dto = new ServiceDTO();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setServiceTypeId(entity.getServiceType().getId());
        dto.setServiceTypeName(entity.getServiceType().getName());
        dto.setBasePrice(entity.getBasePrice());
        dto.setDiscount(entity.getDiscount());
        dto.setIsQuickOrder(entity.getIsQuickOrder());
        dto.setIsActive(entity.getIsActive());
        dto.setEstimatedDays(entity.getEstimatedDays());
        dto.setCreatedAt(entity.getCreatedAt());
        
        BigDecimal finalPrice = calculateFinalPrice(entity.getBasePrice(), entity.getDiscount());
        dto.setFinalPrice(finalPrice);
        
        return dto;
    }
    
    public Service toEntity(ServiceDTO dto) {
        if (dto == null) return null;
        
        Service entity = new Service();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setBasePrice(dto.getBasePrice());
        entity.setDiscount(dto.getDiscount());
        entity.setIsQuickOrder(dto.getIsQuickOrder());
        entity.setIsActive(dto.getIsActive());
        entity.setEstimatedDays(dto.getEstimatedDays());
        
        return entity;
    }
    
    private BigDecimal calculateFinalPrice(BigDecimal basePrice, BigDecimal discount) {
        if (basePrice == null) return BigDecimal.ZERO;
        if (discount == null || discount.compareTo(BigDecimal.ZERO) == 0) return basePrice;
        
        BigDecimal discountAmount = basePrice.multiply(discount)
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return basePrice.subtract(discountAmount);
    }
}