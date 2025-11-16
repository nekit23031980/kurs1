package com.agency.bll.services;

import com.agency.bll.dto.OrderDTO;
import com.agency.bll.dto.OrderServiceDTO;
import com.agency.bll.exceptions.EntityNotFoundException;
import com.agency.bll.exceptions.ValidationException;
import com.agency.bll.mapping.OrderMapper;
import com.agency.dal.entities.*;
import com.agency.dal.uow.IUnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderService implements IOrderService {
    
    private final IUnitOfWork unitOfWork;
    private final OrderMapper mapper;
    
    @Autowired
    public OrderService(IUnitOfWork unitOfWork, OrderMapper mapper) {
        this.unitOfWork = unitOfWork;
        this.mapper = mapper;
    }
    
    @Override
    public OrderDTO createOrder(OrderDTO dto) {
        validateOrderDTO(dto);
        
        User user = unitOfWork.getUserRepository()
            .findById(dto.getUserId())
            .orElseThrow(() -> new EntityNotFoundException("User", dto.getUserId()));
        
        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setComments(dto.getComments());
        
        Set<com.agency.dal.entities.OrderService> orderServices = new HashSet<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        
        for (OrderServiceDTO serviceDTO : dto.getOrderServices()) {
            com.agency.dal.entities.Service service = unitOfWork.getServiceRepository()
                .findById(serviceDTO.getServiceId())
                .orElseThrow(() -> new EntityNotFoundException("Service", serviceDTO.getServiceId()));
            
            com.agency.dal.entities.OrderService orderService = new com.agency.dal.entities.OrderService();
            orderService.setOrder(order);
            orderService.setService(service);
            orderService.setQuantity(serviceDTO.getQuantity());
            orderService.setPriceAtOrder(service.getBasePrice());
            orderService.setDiscountAtOrder(service.getDiscount());
            
            BigDecimal serviceTotal = calculateServiceTotal(
                service.getBasePrice(), 
                service.getDiscount(), 
                serviceDTO.getQuantity()
            );
            totalPrice = totalPrice.add(serviceTotal);
            
            orderServices.add(orderService);
        }
        
        order.setOrderServices(orderServices);
        order.setTotalPrice(totalPrice);
        
        Order savedOrder = unitOfWork.getOrderRepository().save(order);
        unitOfWork.save();
        
        return mapper.toDTO(savedOrder);
    }
    
    @Override
    public OrderDTO updateOrderStatus(Long id, OrderStatus status) {
        Order order = unitOfWork.getOrderRepository()
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order", id));
        
        order.setStatus(status);
        
        if (status == OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }
        
        Order updatedOrder = unitOfWork.getOrderRepository().save(order);
        unitOfWork.save();
        
        return mapper.toDTO(updatedOrder);
    }
    
    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        Order order = unitOfWork.getOrderRepository()
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order", id));
        
        return mapper.toDTO(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getAllOrders() {
        return unitOfWork.getOrderRepository()
            .findAll()
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders(Long userId) {
        return unitOfWork.getOrderRepository()
            .findUserOrdersOrderByDateDesc(userId)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByStatus(OrderStatus status) {
        return unitOfWork.getOrderRepository()
            .findOrdersByStatusOrderByDate(status)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public void cancelOrder(Long id) {
        Order order = unitOfWork.getOrderRepository()
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order", id));
        
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new ValidationException("Cannot cancel completed order");
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        unitOfWork.getOrderRepository().save(order);
        unitOfWork.save();
    }
    
    private BigDecimal calculateServiceTotal(BigDecimal price, BigDecimal discount, Integer quantity) {
        BigDecimal priceAfterDiscount = price;
        
        if (discount != null && discount.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal discountAmount = price.multiply(discount)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            priceAfterDiscount = price.subtract(discountAmount);
        }
        
        return priceAfterDiscount.multiply(BigDecimal.valueOf(quantity));
    }
    
    private void validateOrderDTO(OrderDTO dto) {
        List<String> errors = new ArrayList<>();
        
        if (dto.getUserId() == null) {
            errors.add("User ID is required");
        }
        
        if (dto.getOrderServices() == null || dto.getOrderServices().isEmpty()) {
            errors.add("Order must contain at least one service");
        } else {
            for (OrderServiceDTO service : dto.getOrderServices()) {
                if (service.getServiceId() == null) {
                    errors.add("Service ID is required");
                }
                if (service.getQuantity() == null || service.getQuantity() <= 0) {
                    errors.add("Service quantity must be greater than zero");
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
