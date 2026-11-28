package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.service.UsuarioRegistroService;
import com.mycompany.myapp.service.dto.AdminUserDTO;
import com.mycompany.myapp.service.dto.RegistroUsuarioDTO;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.jhipster.web.util.HeaderUtil;


@RestController
@RequestMapping("/api/usuarios")
@Transactional(rollbackFor = Exception.class)
public class UsuarioResource {

    private static final Logger LOG =
        LoggerFactory.getLogger(
            UsuarioResource.class
        );


    private static final String ENTITY_NAME =
        "usuario";


    @Value(
        "${jhipster.clientApp.name:ejemplo01}"
    )
    private String applicationName;


    private final UsuarioRegistroService
        usuarioRegistroService;


    public UsuarioResource(
        UsuarioRegistroService
            usuarioRegistroService
    ) {
        this.usuarioRegistroService =
            usuarioRegistroService;
    }


    /*
     * Endpoint personalizado utilizado
     * por Blazor para crear una cuenta
     * con contraseña definida por ADMIN.
     *
     * Solamente ADMIN puede ejecutarlo.
     */
    @PostMapping("/registrar")
    @PreAuthorize(
        "hasAuthority('ROLE_ADMIN')"
    )
    public ResponseEntity<AdminUserDTO>
        registrarUsuario(
            @Valid
            @RequestBody
            RegistroUsuarioDTO dto
        )
        throws URISyntaxException {

        LOG.debug(
            "REST request to registrar usuario JHipster : {}",
            dto.getUsername()
        );


        AdminUserDTO usuario =
            usuarioRegistroService
                .registrar(
                    dto
                );


        return ResponseEntity
            .created(
                new URI(
                    "/api/admin/users/"
                    +
                    usuario.getLogin()
                )
            )
            .headers(
                HeaderUtil
                    .createEntityCreationAlert(
                        applicationName,
                        true,
                        ENTITY_NAME,
                        usuario.getLogin()
                    )
            )
            .body(
                usuario
            );
    }
}
