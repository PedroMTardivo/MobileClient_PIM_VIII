package com.example.pim_viii.models;

public class ApiResponse {
    private boolean success;
    private String message;
    private String filePath; // Added for the file path/URL

    // Constructors
    public ApiResponse(boolean success, String message, String filePath) {
        this.success = success;
        this.message = message;
        this.filePath = filePath;
    }

    // Default constructor for Gson, if not using the one above for all cases
    public ApiResponse() {}

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
