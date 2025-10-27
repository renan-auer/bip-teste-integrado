package com.bip.ejb.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class SaldoInsuficienteException extends RuntimeException {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
