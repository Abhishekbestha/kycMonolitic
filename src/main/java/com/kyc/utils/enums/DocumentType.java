package com.kyc.utils.enums;

public enum DocumentType {
    PROOF_OF_IDENTITY(1),
    PROOF_OF_ADDRESS(2);

    private final int value;

    DocumentType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
