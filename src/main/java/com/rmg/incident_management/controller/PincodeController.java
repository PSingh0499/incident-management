package com.rmg.incident_management.controller;

import com.rmg.incident_management.dto.user.PincodeResponse;
import com.rmg.incident_management.service.PincodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pincode")
@RequiredArgsConstructor
public class PincodeController {
    private final PincodeService pincodeService;

    @GetMapping("/{pin}")
    public PincodeResponse lookup(@PathVariable String pin) {
        return pincodeService.lookup(pin);
    }
}