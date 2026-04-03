package com.profitambu.ambulance.web;

import com.profitambu.ambulance.application.AmbulanceService;
import com.profitambu.ambulance.web.dto.AmbulanceLocationUpdateRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ambulances")
public class AmbulanceController {

    private final AmbulanceService ambulanceService;

    public AmbulanceController(AmbulanceService ambulanceService) {
        this.ambulanceService = ambulanceService;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        return ambulanceService.list(tenantId);
    }

    @PutMapping("/{ambulanceId}/location")
    public Map<String, Object> updateLocation(
            @PathVariable("ambulanceId") String ambulanceId,
            @RequestBody AmbulanceLocationUpdateRequest request
    ) {
        return ambulanceService.upsertLocation(ambulanceId, request);
    }

    @GetMapping("/stream")
    public SseEmitter stream(@RequestParam(name = "tenantId", defaultValue = "tenant-demo") String tenantId) {
        return ambulanceService.stream(tenantId);
    }
}
