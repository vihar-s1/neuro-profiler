package io.foundry.neuro_profiler.core.infra.exceptions;

import jakarta.persistence.EntityTransaction;

public class InactiveTransactionException extends InternalException {

    private final EntityTransaction transaction;

    public InactiveTransactionException(EntityTransaction transaction) {
        super(transaction + " in inactive state !!", ErrorCode.INACTIVE_TRANSACTION);
        this.transaction = transaction;
    }

    public EntityTransaction getTransaction() {
        return transaction;
    }
}
