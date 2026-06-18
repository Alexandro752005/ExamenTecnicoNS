package com.ns.examentecnico;

import com.ns.examentecnico.modules.rbac.repositories.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ExamenTecnicoNsBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExamenTecnicoNsBackendApplication.class, args);
    }

    // Arquitectura: Seeder de seguridad transitorio. 
    // Garantiza que los usuarios semilla tengan su contraseña encriptada en BCrypt.
    @Bean
    public CommandLineRunner encryptPasswordsOnStartup(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            
            // ADMIN: Forzamos la actualización sin importar lo que haya en la BD
            usuarioRepository.findByUsername("admin").ifPresent(usuario -> {
                usuario.setPassword(passwordEncoder.encode("admin123"));
                usuarioRepository.save(usuario);
                System.out.println("✅ [SEGURIDAD] Contraseña de 'admin' FORZADA a 'admin123'.");
            });
            
            // VENDEDOR: Forzamos la actualización
            usuarioRepository.findByUsername("vendedor").ifPresent(usuario -> {
                usuario.setPassword(passwordEncoder.encode("vendedor123"));
                usuarioRepository.save(usuario);
                System.out.println("✅ [SEGURIDAD] Contraseña de 'vendedor' FORZADA a 'vendedor123'.");
            });
            
        };
    }
}