package com.agency.bll.services;

import com.agency.bll.dto.OrderDTO;
import com.agency.dal.entities.OrderStatus;
import java.util.List;

public interface IOrderService {
    OrderDTO createOrder(OrderDTO dto);
    OrderDTO updateOrderStatus(Long id, OrderStatus status);
    OrderDTO getOrderById(Long id);
    List<OrderDTO> getAllOrders();
    List<OrderDTO> getUserOrders(Long userId);
    List<OrderDTO> getOrdersByStatus(OrderStatus status);
    void cancelOrder(Long id);
}