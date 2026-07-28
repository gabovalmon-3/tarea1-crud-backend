package com.cenfotec.crudbackend.logic.entity.rol;

import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Order(1)
@Component
public class RolSeeder implements ApplicationListener<ContextRefreshedEvent> {

    public static final String ROL_SUPER_ADMIN = "SUPER-ADMIN-ROLE";
    public static final String ROL_USER = "USER";

    private final RolRepository rolRepository;

    public RolSeeder(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        this.cargarRoles();
    }

    private void cargarRoles() {
        List<String> nombresDeRoles = List.of(ROL_SUPER_ADMIN, ROL_USER);

        nombresDeRoles.forEach(nombreDelRol -> {
            if (rolRepository.findByNombre(nombreDelRol).isEmpty()) {
                Rol rol = new Rol();
                rol.setNombre(nombreDelRol);

                rolRepository.save(rol);
            }
        });
    }
}
