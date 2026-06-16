package com.cenfotec.crudbackend.config;

import com.cenfotec.crudbackend.entity.Rol;
import com.cenfotec.crudbackend.entity.Usuario;
import com.cenfotec.crudbackend.repository.RolRepository;
import com.cenfotec.crudbackend.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    public static final String ROL_SUPER_ADMIN = "SUPER-ADMIN-ROLE";
    public static final String ROL_USER = "USER";

    @Bean
    public CommandLineRunner inicializarDatos(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {

            Rol rolSuperAdmin = rolRepository
                    .findByNombre(ROL_SUPER_ADMIN)
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setNombre(ROL_SUPER_ADMIN);
                        return rolRepository.save(rol);
                    });

            Rol rolUser = rolRepository
                    .findByNombre(ROL_USER)
                    .orElseGet(() -> {
                        Rol rol = new Rol();
                        rol.setNombre(ROL_USER);
                        return rolRepository.save(rol);
                    });

            if (!usuarioRepository.existsByUsername("superadmin")) {
                Usuario superAdmin = new Usuario();
                superAdmin.setUsername("superadmin");
                superAdmin.setPassword(
                        passwordEncoder.encode("Admin123*")
                );
                superAdmin.setActivo(true);
                superAdmin.setRoles(
                        new HashSet<>(Set.of(rolSuperAdmin))
                );

                usuarioRepository.save(superAdmin);
            }

            if (!usuarioRepository.existsByUsername("usuario")) {
                Usuario usuario = new Usuario();
                usuario.setUsername("usuario");
                usuario.setPassword(
                        passwordEncoder.encode("User123*")
                );
                usuario.setActivo(true);
                usuario.setRoles(
                        new HashSet<>(Set.of(rolUser))
                );

                usuarioRepository.save(usuario);
            }
        };
    }
}