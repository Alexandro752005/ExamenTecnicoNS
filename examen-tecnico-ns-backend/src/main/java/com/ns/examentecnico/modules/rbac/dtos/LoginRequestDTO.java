package com.ns.examentecnico.modules.rbac.dtos;

import jakarta.validation.constraints.NotBlank;

public class LoginRequestDTO {

    // Regla de Arquitectura: Validación básica de entrada para evitar procesamientos inútiles
    @NotBlank(message = "El usuario es obligatorio")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    // Getters y Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}