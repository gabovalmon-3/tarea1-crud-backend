package com.cenfotec.crudbackend.rest.auth;

import com.cenfotec.crudbackend.logic.entity.usuario.LoginRequest;
import com.cenfotec.crudbackend.logic.entity.usuario.LoginResponse;
import com.cenfotec.crudbackend.logic.entity.usuario.RegisterRequest;
import com.cenfotec.crudbackend.logic.entity.usuario.UsuarioResponse;
import com.cenfotec.crudbackend.logic.entity.usuario.UsuarioService;
import com.cenfotec.crudbackend.logic.entity.auth.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthRestController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            UsuarioService usuarioService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest
    ) {
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginRequest.getUsername(),
                                loginRequest.getPassword()
                        )
                );

        UserDetails usuario =
                (UserDetails) authentication.getPrincipal();

        String token = jwtService.generarToken(usuario);

        List<String> roles = usuario.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        LoginResponse respuesta = new LoginResponse(
                token,
                "Bearer",
                usuario.getUsername(),
                roles
        );

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/signup")
    public ResponseEntity<UsuarioResponse> registrar(
            @Valid @RequestBody RegisterRequest registerRequest
    ) {
        UsuarioResponse usuarioCreado =
                usuarioService.registrar(registerRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuarioCreado);
    }
}