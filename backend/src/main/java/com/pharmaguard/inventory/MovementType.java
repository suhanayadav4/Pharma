package com.pharmaguard.inventory;

/**
 * Types of immutable inventory ledger movements.
 */
public enum MovementType {
    PURCHASE_INTAKE,
    SALE_DEDUCT,
    SALE_RETURN,
    SUPPLIER_RETURN,
    STOCK_ADJUSTMENT,
    RECALL_QUARANTINE,
    WRITE_OFF,
    TRANSFER_OUT,
    TRANSFER_IN
}
