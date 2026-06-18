package com.ns.examentecnico.modules.rbac.controllers;

import com.ns.examentecnico.modules.rbac.dtos.AuthResponseDTO;
import com.ns.examentecnico.modules.rbac.dtos.LoginRequestDTO;
import com.ns.examentecnico.modules.rbac.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Arquitectura: Se exige @Valid para rechazar payloads mal formados antes de tocar la lógica
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }
}