package com.rmg.incident_management.exception;

public class IncidentClosedException extends RuntimeException {
    public IncidentClosedException(String message) { super(message); }
}