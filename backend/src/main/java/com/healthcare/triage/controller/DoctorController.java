package com.healthcare.triage.controller;

import com.healthcare.triage.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @GetMapping("/nearby")
    public ResponseEntity<Map<String, String>> nearby(
            @RequestParam String specialty,
            @RequestParam Double lat,
            @RequestParam Double lng) {
        return ResponseEntity.ok(doctorService.getNearbyDoctors(specialty, lat, lng));
    }
}
