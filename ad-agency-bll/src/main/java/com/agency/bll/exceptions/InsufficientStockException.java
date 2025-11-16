package com.agency.bll.exceptions;

public class InsufficientStockException extends BusinessException {
    public InsufficientStockException(String materialName) {
        super(String.format("Insufficient stock for material: %s", materialName));
    }
}