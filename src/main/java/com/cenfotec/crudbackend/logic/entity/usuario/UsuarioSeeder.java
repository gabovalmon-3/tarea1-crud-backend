package com.cenfotec.crudbackend.logic.entity.usuario;

import com.cenfotec.crudbackend.logic.entity.rol.Rol;
import com.cenfotec.crudbackend.logic.entity.rol.RolRepository;
import com.cenfotec.crudbackend.logic.entity.rol.RolSeeder;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Order(2)
@Component
public class UsuarioSeeder implements ApplicationListener<ContextRefreshedEvent> {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioSeeder(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        this.crearUsuario(
                "superadmin",
                "Admin123*",
                RolSeeder.ROL_SUPER_ADMIN
        );

        this.crearUsuario(
                "usuario",
                "User123*",
                RolSeeder.ROL_USER
        );
    }

    private void crearUsuario(
            String username,
            String password,
            String nombreDelRol
    ) {
        if (usuarioRepository.existsByUsername(username)) {
            return;
        }

        Rol rol = rolRepository.findByNombre(nombreDelRol)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No se encontró el rol: " + nombreDelRol
                        )
                );

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setActivo(true);
        usuario.setRoles(new HashSet<>(Set.of(rol)));

        usuarioRepository.save(usuario);
    }
}
