package org.example.ems.Exception;

public class FileUploadException extends RuntimeException {
    private final boolean invalidInput;
    public FileUploadException(String message) { this(message, null, false); }
    public FileUploadException(String message, Throwable cause) { this(message, cause, false); }
    public FileUploadException(String message, boolean invalidInput) { this(message, null, invalidInput); }
    private FileUploadException(String message, Throwable cause, boolean invalidInput) {
        super(message, cause);
        this.invalidInput = invalidInput;
    }
    public boolean isInvalidInput() { return invalidInput; }
}
