package com.example.orchestrateur.exception;

public class DownstreamConflictException extends RuntimeException {

    public DownstreamConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
