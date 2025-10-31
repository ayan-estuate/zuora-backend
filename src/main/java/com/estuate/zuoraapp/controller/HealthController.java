package com.estuate.zuoraapp.controller;

import com.estuate.zuoraapp.util.ApiPaths;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthController {
    @GetMapping(ApiPaths.HEALTH)
    public ResponseEntity<?> health() {
        return ResponseEntity.ok().build();
    }
}
