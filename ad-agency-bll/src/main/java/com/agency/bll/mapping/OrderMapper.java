package com.agency.bll.mapping;

import com.agency.bll.dto.OrderDTO;
import com.agency.bll.dto.OrderServiceDTO;
import com.agency.dal.entities.Order;
import com.agency.dal.entities.OrderService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.stream.Collectors;

@Component
public class OrderMapper {
    
    public OrderDTO toDTO(Order entity) {
        if (entity == null) return null;
        
        OrderDTO dto = new OrderDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUser().getId());
        dto.setUserEmail(entity.getUser().getEmail());
        dto.setUserName(entity.getUser().getFirstName() + " " + entity.getUser().getLastName());
        dto.setOrderDate(entity.getOrderDate());
        dto.setStatus(entity.getStatus());
        dto.setTotalPrice(entity.getTotalPrice());
        dto.setComments(entity.getComments());
        dto.setCompletedAt(entity.getCompletedAt());
        
        if (entity.getOrderServices() != null) {
            dto.setOrderServices(
                entity.getOrderServices().stream()
                    .map(this::toOrderServiceDTO)
                    .collect(Collectors.toList())
            );
        }
        
        return dto;
    }
    
    private OrderServiceDTO toOrderServiceDTO(OrderService entity) {
        OrderServiceDTO dto = new OrderServiceDTO();
        dto.setId(entity.getId());
        dto.setServiceId(entity.getService().getId());
        dto.setServiceName(entity.getService().getName());
        dto.setQuantity(entity.getQuantity());
        dto.setPriceAtOrder(entity.getPriceAtOrder());
        dto.setDiscountAtOrder(entity.getDiscountAtOrder());
        
        BigDecimal subtotal = calculateSubtotal(
            entity.getPriceAtOrder(), 
            entity.getDiscountAtOrder(), 
            entity.getQuantity()
        );
        dto.setSubtotal(subtotal);
        
        return dto;
    }
    
    private BigDecimal calculateSubtotal(BigDecimal price, BigDecimal discount, Integer quantity) {
        BigDecimal priceAfterDiscount = price;
        
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountAmount = price.multiply(discount)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            priceAfterDiscount = price.subtract(discountAmount);
        }
        
        return priceAfterDiscount.multiply(BigDecimal.valueOf(quantity));
    }
}