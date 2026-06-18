package com.ns.examentecnico.modules.rbac.dtos;

import java.util.List;

public class AuthResponseDTO {

    private String token;
    private String username;
    private String rol;
    private List<String> permisos; // Se envía al Frontend para cargar Pinia (v-if="hasPermission('...')")

    public AuthResponseDTO(String token, String username, String rol, List<String> permisos) {
        this.token = token;
        this.username = username;
        this.rol = rol;
        this.permisos = permisos;
    }

    // Getters
    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getRol() { return rol; }
    public List<String> getPermisos() { return permisos; }
}