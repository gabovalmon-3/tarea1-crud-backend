package com.cenfotec.crudbackend.logic.entity.usuario;

import java.util.List;

public class LoginResponse {

    private String token;
    private String tipo;
    private String username;
    private List<String> roles;

    public LoginResponse(
            String token,
            String tipo,
            String username,
            List<String> roles
    ) {
        this.token = token;
        this.tipo = tipo;
        this.username = username;
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public String getTipo() {
        return tipo;
    }

    public String getUsername() {
        return username;
    }

    public List<String> getRoles() {
        return roles;
    }
}