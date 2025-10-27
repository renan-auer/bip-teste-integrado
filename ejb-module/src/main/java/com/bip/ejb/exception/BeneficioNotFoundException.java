package com.bip.ejb.exception;

import javax.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class BeneficioNotFoundException extends RuntimeException {
    public BeneficioNotFoundException(String message) {
        super(message);
    }
}
