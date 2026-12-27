package io.github.pulinmori.campussphere.system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.pulinmori.campussphere.system.dto.SystemStatusResponse;

@RestController
@RequestMapping("/api/v1")
public class SystemController {

    @GetMapping("/status")
    public ResponseEntity<SystemStatusResponse> getStatus() {

        SystemStatusResponse response = new SystemStatusResponse(
                "CampusSphere",
                "UP",
                "v1"
        );

        return ResponseEntity.ok(response);
    }
}