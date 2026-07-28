package com.cenfotec.crudbackend.logic.entity.usuario;

import java.util.List;

public class UsuarioResponse {

    private Long id;
    private String username;
    private Boolean activo;
    private List<String> roles;

    public UsuarioResponse(
            Long id,
            String username,
            Boolean activo,
            List<String> roles
    ) {
        this.id = id;
        this.username = username;
        this.activo = activo;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Boolean getActivo() {
        return activo;
    }

    public List<String> getRoles() {
        return roles;
    }
}
