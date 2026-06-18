package com.ns.examentecnico.security;

import com.ns.examentecnico.modules.rbac.entities.PermisoRol;
import com.ns.examentecnico.modules.rbac.entities.Usuario;
import com.ns.examentecnico.modules.rbac.repositories.PermisoRolRepository;
import com.ns.examentecnico.modules.rbac.repositories.UsuarioRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PermisoRolRepository permisoRolRepository;

    public CustomUserDetailsService(UsuarioRepository usuarioRepository, PermisoRolRepository permisoRolRepository) {
        this.usuarioRepository = usuarioRepository;
        this.permisoRolRepository = permisoRolRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // Rol base (Para comprobaciones generales)
        authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getNombre()));

        // Arquitectura: Transformación de la matriz transaccional en Authorities para el @PreAuthorize
        List<PermisoRol> permisos = permisoRolRepository.findByRolId(usuario.getRol().getId());
        for (PermisoRol permiso : permisos) {
            String modulo = permiso.getOpcion().getCodigoModulo(); // Ej: PRODUCTOS
            if (Boolean.TRUE.equals(permiso.getVer())) authorities.add(new SimpleGrantedAuthority(modulo + "_VER"));
            if (Boolean.TRUE.equals(permiso.getCrear())) authorities.add(new SimpleGrantedAuthority(modulo + "_CREAR"));
            if (Boolean.TRUE.equals(permiso.getEditar())) authorities.add(new SimpleGrantedAuthority(modulo + "_EDITAR"));
            if (Boolean.TRUE.equals(permiso.getEliminar())) authorities.add(new SimpleGrantedAuthority(modulo + "_ELIMINAR"));
            if (Boolean.TRUE.equals(permiso.getExportar())) authorities.add(new SimpleGrantedAuthority(modulo + "_EXPORTAR"));
        }

        return new CustomUserDetails(usuario, authorities);
    }
}