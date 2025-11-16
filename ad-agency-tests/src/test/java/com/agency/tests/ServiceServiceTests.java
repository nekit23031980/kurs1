package com.agency.tests;

import com.agency.bll.dto.ServiceDTO;
import com.agency.bll.exceptions.EntityNotFoundException;
import com.agency.bll.exceptions.ValidationException;
import com.agency.bll.mapping.ServiceMapper;
import com.agency.bll.services.ServiceService;
import com.agency.dal.entities.Service;
import com.agency.dal.entities.ServiceType;
import com.agency.dal.repositories.IServiceRepository;
import com.agency.dal.repositories.IServiceTypeRepository;
import com.agency.dal.uow.IUnitOfWork;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ServiceServiceTests {
    
    @Mock
    private IUnitOfWork unitOfWork;
    
    @Mock
    private IServiceRepository serviceRepository;
    
    @Mock
    private IServiceTypeRepository serviceTypeRepository;
    
    private ServiceMapper mapper;
    private ServiceService serviceService;
    
    private ServiceDTO validServiceDTO;
    private Service validService;
    private ServiceType serviceType;
    
    @BeforeEach
    void setUp() {
        // Arrange - Set up test data
        mapper = new ServiceMapper(); // Використовуємо реальний mapper
        serviceService = new ServiceService(unitOfWork, mapper);
        
        serviceType = new ServiceType();
        serviceType.setId(1L);
        serviceType.setName("Digital Marketing");
        
        validServiceDTO = new ServiceDTO();
        validServiceDTO.setId(1L);
        validServiceDTO.setName("Social Media Campaign");
        validServiceDTO.setDescription("Full social media marketing campaign");
        validServiceDTO.setServiceTypeId(1L);
        validServiceDTO.setBasePrice(BigDecimal.valueOf(1000));
        validServiceDTO.setDiscount(BigDecimal.valueOf(10));
        validServiceDTO.setEstimatedDays(14);
        validServiceDTO.setIsQuickOrder(false);
        validServiceDTO.setIsActive(true);
        
        validService = new Service();
        validService.setId(1L);
        validService.setName(validServiceDTO.getName());
        validService.setDescription(validServiceDTO.getDescription());
        validService.setServiceType(serviceType);
        validService.setBasePrice(validServiceDTO.getBasePrice());
        validService.setDiscount(validServiceDTO.getDiscount());
        validService.setIsQuickOrder(false);
        validService.setIsActive(true);
        validService.setEstimatedDays(14);
        validService.setCreatedAt(LocalDateTime.now());
        
        // Налаштування моків для UnitOfWork
        when(unitOfWork.getServiceRepository()).thenReturn(serviceRepository);
        when(unitOfWork.getServiceTypeRepository()).thenReturn(serviceTypeRepository);
    }
    
    @Test
    void createService_ValidData_ReturnsCreatedService() {
        // Arrange
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(serviceType));
        when(serviceRepository.save(any(Service.class))).thenReturn(validService);
        doNothing().when(unitOfWork).save();
        
        // Act
        ServiceDTO result = serviceService.createService(validServiceDTO);
        
        // Assert
        assertNotNull(result);
        assertEquals(validServiceDTO.getName(), result.getName());
        assertEquals(validServiceDTO.getBasePrice(), result.getBasePrice());
        verify(serviceTypeRepository, times(1)).findById(1L);
        verify(serviceRepository, times(1)).save(any(Service.class));
        verify(unitOfWork, times(1)).save();
    }
    
    @Test
    void createService_InvalidServiceType_ThrowsEntityNotFoundException() {
        // Arrange
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        verify(serviceRepository, never()).save(any());
        verify(unitOfWork, never()).save();
    }
    
    @Test
    void createService_NullName_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setName(null);
        
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(error -> error.contains("name is required")));
        verify(serviceRepository, never()).save(any());
    }
    
    @Test
    void createService_EmptyName_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setName("   ");
        
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(error -> error.contains("name is required")));
    }
    
    @Test
    void createService_NegativePrice_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setBasePrice(BigDecimal.valueOf(-100));
        
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(error -> error.contains("price must be greater than zero")));
    }
    
    @Test
    void createService_ZeroPrice_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setBasePrice(BigDecimal.ZERO);
        
        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
    }
    
    @Test
    void createService_DiscountOverHundred_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setDiscount(BigDecimal.valueOf(150));
        
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(error -> error.contains("Discount must be between 0 and 100")));
    }
    
    @Test
    void createService_NegativeDiscount_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setDiscount(BigDecimal.valueOf(-10));
        
        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
    }
    
    @Test
    void createService_InvalidEstimatedDays_ThrowsValidationException() {
        // Arrange
        validServiceDTO.setEstimatedDays(0);
        
        // Act & Assert
        ValidationException exception = assertThrows(ValidationException.class, () -> {
            serviceService.createService(validServiceDTO);
        });
        
        assertTrue(exception.getErrors().stream()
            .anyMatch(error -> error.contains("Estimated days must be greater than zero")));
    }
    
    @Test
    void getServiceById_ExistingId_ReturnsService() {
        // Arrange
        when(serviceRepository.findById(1L)).thenReturn(Optional.of(validService));
        
        // Act
        ServiceDTO result = serviceService.getServiceById(1L);
        
        // Assert
        assertNotNull(result);
        assertEquals(validService.getName(), result.getName());
        assertEquals(validService.getId(), result.getId());
        verify(serviceRepository, times(1)).findById(1L);
    }
    
    @Test
    void getServiceById_NonExistingId_ThrowsEntityNotFoundException() {
        // Arrange
        when(serviceRepository.findById(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class, () -> {
            serviceService.getServiceById(999L);
        });
        
        assertTrue(exception.getMessage().contains("999"));
        verify(serviceRepository, times(1)).findById(999L);
    }
    
    @Test
    void getAllServices_ReturnsAllServices() {
        // Arrange
        Service service2 = new Service();
        service2.setId(2L);
        service2.setName("SEO Optimization");
        service2.setServiceType(serviceType);
        service2.setBasePrice(BigDecimal.valueOf(500));
        service2.setDiscount(BigDecimal.ZERO);
        service2.setIsActive(true);
        service2.setIsQuickOrder(false);
        service2.setEstimatedDays(10);
        service2.setCreatedAt(LocalDateTime.now());
        
        List<Service> services = Arrays.asList(validService, service2);
        when(serviceRepository.findAll()).thenReturn(services);
        
        // Act
        List<ServiceDTO> result = serviceService.getAllServices();
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(serviceRepository, times(1)).findAll();
    }
    
    @Test
    void getActiveServices_ReturnsOnlyActiveServices() {
        // Arrange
        List<Service> activeServices = Arrays.asList(validService);
        when(serviceRepository.findByIsActive(true)).thenReturn(activeServices);
        
        // Act
        List<ServiceDTO> result = serviceService.getActiveServices();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIsActive());
        verify(serviceRepository, times(1)).findByIsActive(true);
    }
    
    @Test
    void updateService_ValidData_ReturnsUpdatedService() {
        // Arrange
        ServiceDTO updateDTO = new ServiceDTO();
        updateDTO.setName("Updated Campaign");
        updateDTO.setDescription("Updated description");
        updateDTO.setServiceTypeId(1L);
        updateDTO.setBasePrice(BigDecimal.valueOf(1200));
        updateDTO.setDiscount(BigDecimal.valueOf(15));
        updateDTO.setIsQuickOrder(true);
        updateDTO.setIsActive(true);
        updateDTO.setEstimatedDays(10);
        
        when(serviceRepository.findById(1L)).thenReturn(Optional.of(validService));
        when(serviceRepository.save(any(Service.class))).thenReturn(validService);
        doNothing().when(unitOfWork).save();
        
        // Act
        ServiceDTO result = serviceService.updateService(1L, updateDTO);
        
        // Assert
        assertNotNull(result);
        verify(serviceRepository, times(1)).findById(1L);
        verify(serviceRepository, times(1)).save(any(Service.class));
        verify(unitOfWork, times(1)).save();
    }
    
    @Test
    void deleteService_ExistingId_DeletesService() {
        // Arrange
        when(serviceRepository.existsById(1L)).thenReturn(true);
        doNothing().when(serviceRepository).deleteById(1L);
        doNothing().when(unitOfWork).save();
        
        // Act
        serviceService.deleteService(1L);
        
        // Assert
        verify(serviceRepository, times(1)).existsById(1L);
        verify(serviceRepository, times(1)).deleteById(1L);
        verify(unitOfWork, times(1)).save();
    }
    
    @Test
    void deleteService_NonExistingId_ThrowsEntityNotFoundException() {
        // Arrange
        when(serviceRepository.existsById(999L)).thenReturn(false);
        
        // Act & Assert
        assertThrows(EntityNotFoundException.class, () -> {
            serviceService.deleteService(999L);
        });
        
        verify(serviceRepository, times(1)).existsById(999L);
        verify(serviceRepository, never()).deleteById(any());
    }
    
    @Test
    void getServicesWithDiscount_ReturnsDiscountedServices() {
        // Arrange
        List<Service> discountedServices = Arrays.asList(validService);
        when(serviceRepository.findServicesWithDiscount()).thenReturn(discountedServices);
        
        // Act
        List<ServiceDTO> result = serviceService.getServicesWithDiscount();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getDiscount().compareTo(BigDecimal.ZERO) > 0);
        verify(serviceRepository, times(1)).findServicesWithDiscount();
    }
    
    @Test
    void searchServices_WithQuery_ReturnsMatchingServices() {
        // Arrange
        String query = "Social";
        List<Service> searchResults = Arrays.asList(validService);
        when(serviceRepository.searchServices(query)).thenReturn(searchResults);
        
        // Act
        List<ServiceDTO> result = serviceService.searchServices(query);
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(serviceRepository, times(1)).searchServices(query);
    }
    
    @Test
    void searchServices_EmptyQuery_ReturnsAllServices() {
        // Arrange
        List<Service> allServices = Arrays.asList(validService);
        when(serviceRepository.findAll()).thenReturn(allServices);
        
        // Act
        List<ServiceDTO> result = serviceService.searchServices("");
        
        // Assert
        assertNotNull(result);
        verify(serviceRepository, times(1)).findAll();
        verify(serviceRepository, never()).searchServices(any());
    }
}