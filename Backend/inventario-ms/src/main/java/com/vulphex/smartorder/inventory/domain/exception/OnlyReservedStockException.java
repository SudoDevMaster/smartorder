package com.vulphex.smartorder.inventory.domain.exception;


public class OnlyReservedStockException extends RuntimeException {
    public OnlyReservedStockException(String message) {
        super(message);
    }
}
