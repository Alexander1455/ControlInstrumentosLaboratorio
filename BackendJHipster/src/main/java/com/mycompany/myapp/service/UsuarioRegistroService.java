package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Authority;
import com.mycompany.myapp.domain.User;
import com.mycompany.myapp.repository.AuthorityRepository;
import com.mycompany.myapp.repository.UserRepository;
import com.mycompany.myapp.security.AuthoritiesConstants;
import com.mycompany.myapp.service.dto.AdminUserDTO;
import com.mycompany.myapp.service.dto.RegistroUsuarioDTO;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional
public class UsuarioRegistroService {

    private static final String ENTITY_NAME =
        "usuario";


    private final UserRepository userRepository;

    private final AuthorityRepository
        authorityRepository;

    private final PasswordEncoder
        passwordEncoder;


    public UsuarioRegistroService(
        UserRepository userRepository,
        AuthorityRepository authorityRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository =
            userRepository;

        this.authorityRepository =
            authorityRepository;

        this.passwordEncoder =
            passwordEncoder;
    }


    public AdminUserDTO registrar(
        RegistroUsuarioDTO dto
    ) {

        String username =
            dto.getUsername()
                .trim()
                .toLowerCase(
                    Locale.ROOT
                );


        String correo =
            dto.getCorreo()
                .trim()
                .toLowerCase(
                    Locale.ROOT
                );


        String nombreRol =
            dto.getRol()
                .trim()
                .toUpperCase(
                    Locale.ROOT
                );


        /*
         * Solamente permitimos crear
         * TECNICO o CONSULTA.
         *
         * ADMIN ya existe y es la
         * cuenta administrativa principal.
         */
        if (
            !nombreRol.equals("TECNICO")
            &&
            !nombreRol.equals("CONSULTA")
        ) {
            throw new BadRequestAlertException(
                "Solo se pueden registrar usuarios TECNICO o CONSULTA",
                ENTITY_NAME,
                "rolinvalido"
            );
        }


        /*
         * Validar username duplicado
         * directamente en JHI_USER.
         */
        if (
            userRepository
                .findOneByLogin(
                    username
                )
                .isPresent()
        ) {
            throw new BadRequestAlertException(
                "El nombre de usuario ya existe",
                ENTITY_NAME,
                "usernameexists"
            );
        }


        /*
         * Validar correo duplicado
         * directamente en JHI_USER.
         */
        if (
            userRepository
                .findOneByEmailIgnoreCase(
                    correo
                )
                .isPresent()
        ) {
            throw new BadRequestAlertException(
                "El correo ya existe",
                ENTITY_NAME,
                "emailexists"
            );
        }


        /*
         * Crear usuario JHipster.
         *
         * Este objeto se guarda en:
         *
         * JHI_USER
         */
        User user =
            new User();


        user.setLogin(
            username
        );


        user.setEmail(
            correo
        );


        /*
         * La contraseña NO se guarda
         * como texto.
         *
         * PasswordEncoder utiliza BCrypt.
         */
        user.setPassword(
            passwordEncoder.encode(
                dto.getPassword()
            )
        );


        /*
         * true = ACTIVO
         * false = INACTIVO
         */
        user.setActivated(
            true
        );


        user.setLangKey(
            "es"
        );


        /*
         * Authorities que serán guardadas
         * mediante JHI_USER_AUTHORITY.
         */
        Set<Authority> authorities =
            new HashSet<>();


        /*
         * Todo usuario funcional también
         * tendrá ROLE_USER.
         */
        Authority authorityUser =
            authorityRepository
                .findById(
                    AuthoritiesConstants.USER
                )
                .orElseThrow(
                    () ->
                        new BadRequestAlertException(
                            "ROLE_USER no existe",
                            ENTITY_NAME,
                            "roleusernotfound"
                        )
                );


        authorities.add(
            authorityUser
        );


        /*
         * Determinar authority funcional.
         */
        String authorityNombre;


        if (
            nombreRol.equals(
                "TECNICO"
            )
        ) {
            authorityNombre =
                AuthoritiesConstants.TECNICO;
        }
        else {
            authorityNombre =
                AuthoritiesConstants.CONSULTA;
        }


        Authority authorityFuncional =
            authorityRepository
                .findById(
                    authorityNombre
                )
                .orElseThrow(
                    () ->
                        new BadRequestAlertException(
                            "La authority del rol no existe",
                            ENTITY_NAME,
                            "rolnotfound"
                        )
                );


        authorities.add(
            authorityFuncional
        );


        /*
         * Relaciona JHI_USER con
         * JHI_AUTHORITY.
         *
         * Hibernate administrará:
         *
         * JHI_USER_AUTHORITY
         */
        user.setAuthorities(
            authorities
        );


        /*
         * Guardar solamente en JHI_USER.
         *
         * Ya NO se crea registro
         * en nuestra tabla USUARIO.
         */
        User guardado =
            userRepository.save(
                user
            );


        /*
         * AdminUserDTO incluye:
         *
         * login
         * email
         * activated
         * authorities
         * auditoría
         */
        return new AdminUserDTO(
            guardado
        );
    }
}
