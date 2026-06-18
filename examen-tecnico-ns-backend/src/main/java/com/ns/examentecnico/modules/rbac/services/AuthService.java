package com.ns.examentecnico.modules.rbac.services;

import com.ns.examentecnico.modules.rbac.dtos.AuthResponseDTO;
import com.ns.examentecnico.modules.rbac.dtos.LoginRequestDTO;
import com.ns.examentecnico.security.CustomUserDetails;
import com.ns.examentecnico.security.CustomUserDetailsService;
import com.ns.examentecnico.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        // 1. Delegamos la validación física de la contraseña al AuthenticationManager de Spring
        // Si falla, lanza automáticamente una excepción (BadCredentialsException) que será capturada globalmente
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        // 2. Si es exitoso, cargamos el usuario y sus permisos
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(request.getUsername());

        // 3. Generamos el JWT
        String jwtToken = jwtService.generateToken(userDetails);

        // 4. Mapeamos las autoridades (permisos) a una lista de Strings para el Frontend
        List<String> permisos = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String rolName = userDetails.getUsuario().getRol().getNombre();

        return new AuthResponseDTO(jwtToken, userDetails.getUsername(), rolName, permisos);
    }
}