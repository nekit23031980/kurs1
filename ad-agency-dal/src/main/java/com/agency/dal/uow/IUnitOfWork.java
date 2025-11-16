package com.agency.dal.uow;

import com.agency.dal.repositories.*;

public interface IUnitOfWork {
    IUserRepository getUserRepository();
    IServiceRepository getServiceRepository();
    IServiceTypeRepository getServiceTypeRepository();
    IOrderRepository getOrderRepository();
    IPrintingMaterialRepository getPrintingMaterialRepository();
    
    void save();
    void rollback();
}