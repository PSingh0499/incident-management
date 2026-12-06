package com.rmg.incident_management.dto;

public record LoginResponse(String token, String tokenType, UserResponse user) {}