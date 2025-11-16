package com.agency.dal.uow;

import com.agency.dal.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

@Component
public class UnitOfWork implements IUnitOfWork {
    
    @PersistenceContext
    private EntityManager entityManager;
    
    private final IUserRepository userRepository;
    private final IServiceRepository serviceRepository;
    private final IServiceTypeRepository serviceTypeRepository;
    private final IOrderRepository orderRepository;
    private final IPrintingMaterialRepository printingMaterialRepository;
    
    @Autowired
    public UnitOfWork(
            IUserRepository userRepository,
            IServiceRepository serviceRepository,
            IServiceTypeRepository serviceTypeRepository,
            IOrderRepository orderRepository,
            IPrintingMaterialRepository printingMaterialRepository) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.serviceTypeRepository = serviceTypeRepository;
        this.orderRepository = orderRepository;
        this.printingMaterialRepository = printingMaterialRepository;
    }
    
    @Override
    public IUserRepository getUserRepository() {
        return userRepository;
    }
    
    @Override
    public IServiceRepository getServiceRepository() {
        return serviceRepository;
    }
    
    @Override
    public IServiceTypeRepository getServiceTypeRepository() {
        return serviceTypeRepository;
    }
    
    @Override
    public IOrderRepository getOrderRepository() {
        return orderRepository;
    }
    
    @Override
    public IPrintingMaterialRepository getPrintingMaterialRepository() {
        return printingMaterialRepository;
    }
    
    @Override
    @Transactional
    public void save() {
        entityManager.flush();
    }
    
    @Override
    public void rollback() {
        entityManager.clear();
    }
}