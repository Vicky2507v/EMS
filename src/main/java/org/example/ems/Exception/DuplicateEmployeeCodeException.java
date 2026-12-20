package org.example.ems.Exception;

public class DuplicateEmployeeCodeException extends RuntimeException {
    public DuplicateEmployeeCodeException(String message) { super(message); }
}
