package com.agency.dal.repositories;

import com.agency.dal.entities.Service;
import com.agency.dal.entities.ServiceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface IServiceRepository extends JpaRepository<Service, Long> {
    List<Service> findByServiceType(ServiceType serviceType);
    List<Service> findByIsActive(Boolean isActive);
    List<Service> findByIsQuickOrder(Boolean isQuickOrder);
    List<Service> findByDiscountGreaterThan(BigDecimal discount);
    
    @Query("SELECT s FROM Service s WHERE s.isActive = true AND s.discount > 0 ORDER BY s.discount DESC")
    List<Service> findServicesWithDiscount();
    
    @Query("SELECT s FROM Service s WHERE s.name LIKE %:search% OR s.description LIKE %:search%")
    List<Service> searchServices(@Param("search") String search);
    
    @Query("SELECT s FROM Service s WHERE s.serviceType.id = :typeId AND s.isActive = true")
    List<Service> findActiveServicesByType(@Param("typeId") Long typeId);
}