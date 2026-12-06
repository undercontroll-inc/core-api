package com.undercontroll.presentation.rest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "Bearer Authentication")
public class AlertSimulationController {
    @Operation(summary = "Simulate a server error for operational alerts (administrator only)")
    @ApiResponse(responseCode = "500", description = "Intentional server error")
    @PostMapping("/v1/api/admin/diagnostics/server-error")
    public void simulateServerError() {
        throw new IllegalStateException("Administrator requested a simulated server error");
    }
}
