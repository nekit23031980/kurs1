package com.agency.bll.services;

import com.agency.bll.dto.ServiceDTO;
import com.agency.bll.exceptions.EntityNotFoundException;
import com.agency.bll.exceptions.ValidationException;
import com.agency.bll.mapping.ServiceMapper;
import com.agency.dal.entities.Service;
import com.agency.dal.entities.ServiceType;
import com.agency.dal.uow.IUnitOfWork;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
@Transactional
public class ServiceService implements IServiceService {
    
    private final IUnitOfWork unitOfWork;
    private final ServiceMapper mapper;
    
    @Autowired
    public ServiceService(IUnitOfWork unitOfWork, ServiceMapper mapper) {
        this.unitOfWork = unitOfWork;
        this.mapper = mapper;
    }
    
    @Override
    public ServiceDTO createService(ServiceDTO dto) {
        validateServiceDTO(dto);
        
        ServiceType serviceType = unitOfWork.getServiceTypeRepository()
            .findById(dto.getServiceTypeId())
            .orElseThrow(() -> new EntityNotFoundException("ServiceType", dto.getServiceTypeId()));
        
        Service entity = mapper.toEntity(dto);
        entity.setServiceType(serviceType);
        entity.setCreatedAt(LocalDateTime.now());
        
        Service savedEntity = unitOfWork.getServiceRepository().save(entity);
        unitOfWork.save();
        
        return mapper.toDTO(savedEntity);
    }
    
    @Override
    public ServiceDTO updateService(Long id, ServiceDTO dto) {
        Service existingService = unitOfWork.getServiceRepository()
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Service", id));
        
        validateServiceDTO(dto);
        
        if (dto.getServiceTypeId() != null && 
            !dto.getServiceTypeId().equals(existingService.getServiceType().getId())) {
            ServiceType serviceType = unitOfWork.getServiceTypeRepository()
                .findById(dto.getServiceTypeId())
                .orElseThrow(() -> new EntityNotFoundException("ServiceType", dto.getServiceTypeId()));
            existingService.setServiceType(serviceType);
        }
        
        existingService.setName(dto.getName());
        existingService.setDescription(dto.getDescription());
        existingService.setBasePrice(dto.getBasePrice());
        existingService.setDiscount(dto.getDiscount());
        existingService.setIsQuickOrder(dto.getIsQuickOrder());
        existingService.setIsActive(dto.getIsActive());
        existingService.setEstimatedDays(dto.getEstimatedDays());
        existingService.setUpdatedAt(LocalDateTime.now());
        
        Service updatedService = unitOfWork.getServiceRepository().save(existingService);
        unitOfWork.save();
        
        return mapper.toDTO(updatedService);
    }
    
    @Override
    public void deleteService(Long id) {
        if (!unitOfWork.getServiceRepository().existsById(id)) {
            throw new EntityNotFoundException("Service", id);
        }
        
        unitOfWork.getServiceRepository().deleteById(id);
        unitOfWork.save();
    }
    
    @Override
    @Transactional(readOnly = true)
    public ServiceDTO getServiceById(Long id) {
        Service entity = unitOfWork.getServiceRepository()
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Service", id));
        
        return mapper.toDTO(entity);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getAllServices() {
        return unitOfWork.getServiceRepository()
            .findAll()
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getActiveServices() {
        return unitOfWork.getServiceRepository()
            .findByIsActive(true)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getServicesByType(Long typeId) {
        return unitOfWork.getServiceRepository()
            .findActiveServicesByType(typeId)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getServicesWithDiscount() {
        return unitOfWork.getServiceRepository()
            .findServicesWithDiscount()
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> getQuickOrderServices() {
        return unitOfWork.getServiceRepository()
            .findByIsQuickOrder(true)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ServiceDTO> searchServices(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllServices();
        }
        
        return unitOfWork.getServiceRepository()
            .searchServices(query)
            .stream()
            .map(mapper::toDTO)
            .collect(Collectors.toList());
    }
    
    private void validateServiceDTO(ServiceDTO dto) {
        List<String> errors = new ArrayList<>();
        
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            errors.add("Service name is required");
        }
        
        if (dto.getBasePrice() == null || dto.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            errors.add("Base price must be greater than zero");
        }
        
        if (dto.getDiscount() != null && 
            (dto.getDiscount().compareTo(BigDecimal.ZERO) < 0 || 
             dto.getDiscount().compareTo(BigDecimal.valueOf(100)) > 0)) {
            errors.add("Discount must be between 0 and 100");
        }
        
        if (dto.getEstimatedDays() == null || dto.getEstimatedDays() <= 0) {
            errors.add("Estimated days must be greater than zero");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}