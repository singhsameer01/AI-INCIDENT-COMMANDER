package com.incidentcommander.common.exception;

public class ToolExecutionException extends RuntimeException {

    public ToolExecutionException(String toolName, String message) {
        super("Tool execution failed [" + toolName + "]: " + message);
    }

    public ToolExecutionException(String toolName, String message, Throwable cause) {
        super("Tool execution failed [" + toolName + "]: " + message, cause);
    }
}
