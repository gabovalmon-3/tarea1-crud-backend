package com.cenfotec.crudbackend.logic.entity.usuario;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cenfotec.crudbackend.logic.entity.rol.Rol;
import com.cenfotec.crudbackend.logic.entity.rol.RolRepository;
import com.cenfotec.crudbackend.logic.entity.rol.RolSeeder;
import com.cenfotec.crudbackend.logic.exceptions.ResourceNotFoundException;
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listarTodos(Pageable pageable) {
        return usuarioRepository.findAll(pageable)
                .map(this::convertirAResponse);
    }

    @Transactional
    public UsuarioResponse registrar(RegisterRequest registerRequest) {

        if (usuarioRepository.existsByUsername(registerRequest.getUsername())) {
            throw new IllegalStateException(
                    "Ya existe un usuario con el username: "
                            + registerRequest.getUsername()
            );
        }

        Rol rolUser = rolRepository.findByNombre(RolSeeder.ROL_USER)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No se encontró el rol: " + RolSeeder.ROL_USER
                        )
                );

        Usuario usuario = new Usuario();
        usuario.setUsername(registerRequest.getUsername());
        usuario.setPassword(
                passwordEncoder.encode(registerRequest.getPassword())
        );
        usuario.setActivo(true);
        usuario.setRoles(new HashSet<>(Set.of(rolUser)));

        Usuario usuarioCreado = usuarioRepository.save(usuario);

        return convertirAResponse(usuarioCreado);
    }

    private UsuarioResponse convertirAResponse(Usuario usuario) {
        List<String> roles = usuario.getRoles()
                .stream()
                .map(Rol::getNombre)
                .toList();

        return new UsuarioResponse(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getActivo(),
                roles
        );
    }
}
