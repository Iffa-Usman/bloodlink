package com.bloodlink.exception;

/** Thrown when an action breaks a BloodLink rule. Controllers show the message to the user. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
