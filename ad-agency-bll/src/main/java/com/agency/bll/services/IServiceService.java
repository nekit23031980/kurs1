package com.agency.bll.services;

import com.agency.bll.dto.ServiceDTO;
import java.util.List;

public interface IServiceService {
    ServiceDTO createService(ServiceDTO dto);
    ServiceDTO updateService(Long id, ServiceDTO dto);
    void deleteService(Long id);
    ServiceDTO getServiceById(Long id);
    List<ServiceDTO> getAllServices();
    List<ServiceDTO> getActiveServices();
    List<ServiceDTO> getServicesByType(Long typeId);
    List<ServiceDTO> getServicesWithDiscount();
    List<ServiceDTO> getQuickOrderServices();
    List<ServiceDTO> searchServices(String query);
}