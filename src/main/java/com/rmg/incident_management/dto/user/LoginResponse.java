package com.rmg.incident_management.dto.user;

public record LoginResponse(String token, String tokenType, UserResponse user) {}