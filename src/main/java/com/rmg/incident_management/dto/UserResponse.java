package com.rmg.incident_management.dto;


public record UserResponse(Long id, String name, String email, String phone,
                           String address, String pincode, String city,
                           String state, String country) {}
