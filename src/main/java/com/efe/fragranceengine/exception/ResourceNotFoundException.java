package com.efe.fragranceengine.exception;

// A custom error we can throw when something is missing
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}