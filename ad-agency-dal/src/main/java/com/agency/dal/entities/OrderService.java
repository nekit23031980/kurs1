package com.agency.dal.entities;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_services")
public class OrderService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;
    
    @Column(nullable = false)
    private Integer quantity;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal priceAtOrder;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal discountAtOrder = BigDecimal.ZERO;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public BigDecimal getPriceAtOrder() { return priceAtOrder; }
    public void setPriceAtOrder(BigDecimal priceAtOrder) { this.priceAtOrder = priceAtOrder; }
    
    public BigDecimal getDiscountAtOrder() { return discountAtOrder; }
    public void setDiscountAtOrder(BigDecimal discountAtOrder) { this.discountAtOrder = discountAtOrder; }
}