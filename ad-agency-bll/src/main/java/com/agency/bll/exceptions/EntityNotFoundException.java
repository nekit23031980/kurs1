package com.agency.bll.exceptions;

public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(String entityName, Long id) {
        super(String.format("%s with ID %d not found", entityName, id));
    }
    
    public EntityNotFoundException(String message) {
        super(message);
    }
}