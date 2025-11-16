package com.agency.dal.repositories;

import com.agency.dal.entities.MaterialType;
import com.agency.dal.entities.PrintingMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IPrintingMaterialRepository extends JpaRepository<PrintingMaterial, Long> {
    List<PrintingMaterial> findByMaterialType(MaterialType materialType);
    List<PrintingMaterial> findByIsAvailable(Boolean isAvailable);
    
    @Query("SELECT pm FROM PrintingMaterial pm WHERE pm.stockQuantity > 0")
    List<PrintingMaterial> findInStock();
    
    @Query("SELECT pm FROM PrintingMaterial pm WHERE pm.stockQuantity = 0 OR pm.stockQuantity < :threshold")
    List<PrintingMaterial> findLowStock(@Param("threshold") Integer threshold);
}