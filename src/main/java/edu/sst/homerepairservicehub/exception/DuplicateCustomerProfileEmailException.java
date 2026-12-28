package edu.sst.homerepairservicehub.exception;

public class DuplicateCustomerProfileEmailException extends RuntimeException {
    public DuplicateCustomerProfileEmailException() {
        super("Email already in use");
    }
}
