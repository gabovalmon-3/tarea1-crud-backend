package com.cenfotec.crudbackend.rest.usuario;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cenfotec.crudbackend.logic.entity.http.GlobalResponseHandler;
import com.cenfotec.crudbackend.logic.entity.http.HttpResponse;
import com.cenfotec.crudbackend.logic.entity.http.Meta;
import com.cenfotec.crudbackend.logic.entity.usuario.UsuarioResponse;
import com.cenfotec.crudbackend.logic.entity.usuario.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    private final UsuarioService usuarioService;
    private final GlobalResponseHandler globalResponseHandler;

    public UsuarioRestController(
            UsuarioService usuarioService,
            GlobalResponseHandler globalResponseHandler
    ) {
        this.usuarioService = usuarioService;
        this.globalResponseHandler = globalResponseHandler;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SUPER-ADMIN-ROLE')")
    public ResponseEntity<HttpResponse<List<UsuarioResponse>>> listarTodos(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request
    ) {
        Pageable pageable = PageRequest.of(page - 1, size);

        Page<UsuarioResponse> paginaDeUsuarios =
                usuarioService.listarTodos(pageable);

        Meta meta = new Meta(
                request.getMethod(),
                request.getRequestURL().toString()
        );

        meta.setTotalPages(paginaDeUsuarios.getTotalPages());
        meta.setTotalElements(paginaDeUsuarios.getTotalElements());
        meta.setPageNumber(paginaDeUsuarios.getNumber() + 1);
        meta.setPageSize(paginaDeUsuarios.getSize());

        return globalResponseHandler.handleResponse(
                "Usuarios obtenidos correctamente",
                paginaDeUsuarios.getContent(),
                HttpStatus.OK,
                meta
        );
    }
}