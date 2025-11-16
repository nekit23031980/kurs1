package com.agency.pl.models;

import java.math.BigDecimal;

public class ServiceRequest {
    private String name;
    private String description;
    private Long serviceTypeId;
    private BigDecimal basePrice;
    private BigDecimal discount;
    private Boolean isQuickOrder;
    private Integer estimatedDays;
    
    public ServiceRequest() {}
    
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
    
    public Long getServiceTypeId() { 
        return serviceTypeId; 
    }
    
    public void setServiceTypeId(Long serviceTypeId) { 
        this.serviceTypeId = serviceTypeId; 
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
}