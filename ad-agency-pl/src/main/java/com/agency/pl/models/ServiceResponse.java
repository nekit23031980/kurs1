package com.agency.pl.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ServiceResponse {
    private Long id;
    private String name;
    private String description;
    private String serviceTypeName;
    private BigDecimal basePrice;
    private BigDecimal discount;
    private BigDecimal finalPrice;
    private Boolean isQuickOrder;
    private Integer estimatedDays;
    private LocalDateTime createdAt;
    
    public ServiceResponse() {}
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }
    
    public String getName() { 
        return name; 
    }
    
    public void setName(String name) { 
        this.name = name; 
    }
    
    public String getDescription() { 
        return description; 
    }
    
    public void setDescription(String description) { 
        this.description = description; 
    }
    
    public String getServiceTypeName() { 
        return serviceTypeName; 
    }
    
    public void setServiceTypeName(String serviceTypeName) { 
        this.serviceTypeName = serviceTypeName; 
    }
    
    public BigDecimal getBasePrice() { 
        return basePrice; 
    }
    
    public void setBasePrice(BigDecimal basePrice) { 
        this.basePrice = basePrice; 
    }
    
    public BigDecimal getDiscount() { 
        return discount; 
    }
    
    public void setDiscount(BigDecimal discount) { 
        this.discount = discount; 
    }
    
    public BigDecimal getFinalPrice() { 
        return finalPrice; 
    }
    
    public void setFinalPrice(BigDecimal finalPrice) { 
        this.finalPrice = finalPrice; 
    }
    
    public Boolean getIsQuickOrder() { 
        return isQuickOrder; 
    }
    
    public void setIsQuickOrder(Boolean isQuickOrder) { 
        this.isQuickOrder = isQuickOrder; 
    }
    
    public Integer getEstimatedDays() { 
        return estimatedDays; 
    }
    
    public void setEstimatedDays(Integer estimatedDays) { 
        this.estimatedDays = estimatedDays; 
    }
    
    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    }
    
    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }
}