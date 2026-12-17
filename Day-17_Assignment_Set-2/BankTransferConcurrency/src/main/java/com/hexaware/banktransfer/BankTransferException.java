package com.hexaware.banktransfer;

public class BankTransferException extends Exception {
    public BankTransferException(String message, Throwable cause) {
        super(message, cause);
    }

    public BankTransferException(String message) {
        super(message);
    }
}
