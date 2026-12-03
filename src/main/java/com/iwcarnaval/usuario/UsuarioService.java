package com.iwcarnaval.usuario;

import com.iwcarnaval.common.Email;
import com.iwcarnaval.common.NotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de aplicación: gestión de cuentas de usuario (requisito «Control de acceso»).
 *
 * <p>Es el único sitio donde se codifica la contraseña: la entidad solo guarda el hash.</p>
 */
@Service
@Transactional
public class UsuarioService {

    /** Longitud mínima de la contraseña. */
    static final int LONGITUD_MINIMA = 8;

    private final UsuarioRepository usuarios;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Crea una cuenta.
     *
     * @param username nombre de usuario único
     * @param password contraseña en claro (se guarda codificada)
     * @param rol      rol del usuario
     * @param email    correo (opcional, puede ser {@code null} o vacío)
     * @return la entidad creada
     * @throws UsuarioException si el nombre ya existe o la contraseña es demasiado corta
     */
    public Usuario crear(String username, String password, Rol rol, String email) {
        if (usuarios.existsByUsername(username)) {
            throw UsuarioException.yaExiste(username);
        }
        if (password == null || password.length() < LONGITUD_MINIMA) {
            throw UsuarioException.contrasenaCorta(LONGITUD_MINIMA);
        }
        Usuario usuario = new Usuario(username, passwordEncoder.encode(password), rol);
        if (email != null && !email.isBlank()) {
            usuario.setEmail(new Email(email));
        }
        return usuarios.save(usuario);
    }

    /**
     * Cambia la contraseña de una cuenta.
     *
     * @param id       cuenta
     * @param password nueva contraseña en claro
     */
    public void cambiarContrasena(UUID id, String password) {
        if (password == null || password.length() < LONGITUD_MINIMA) {
            throw UsuarioException.contrasenaCorta(LONGITUD_MINIMA);
        }
        buscar(id).setPasswordHash(passwordEncoder.encode(password));
    }

    /**
     * Desactiva una cuenta: no podrá iniciar sesión.
     *
     * <p>Un administrador no puede desactivarse a sí mismo ni desactivar a otros administradores.
     * La regla se comprueba aquí, en la lógica de negocio, además de deshabilitar el botón en la pantalla.</p>
     *
     * @param id          cuenta que se desactiva
     * @param solicitante nombre de usuario de quien pide la operación
     * @throws UsuarioException si la cuenta es la del propio solicitante o es de un administrador
     */
    public void desactivar(UUID id, String solicitante) {
        Usuario objetivo = buscar(id);
        if (objetivo.getUsername().equals(solicitante)) {
            throw UsuarioException.desactivacionPropia();
        }
        if (objetivo.getRol() == Rol.MUNICIPAL) {
            throw UsuarioException.desactivacionDeAdministrador(objetivo.getUsername());
        }
        objetivo.desactivar();
    }

    /** Reactiva la cuenta. */
    public void activar(UUID id) {
        buscar(id).activar();
    }

    /** @return todas las cuentas ordenadas por nombre de usuario */
    @Transactional(readOnly = true)
    public List<UsuarioResumen> listar() {
        return usuarios.findAllByOrderByUsernameAsc().stream().map(UsuarioResumen::of).toList();
    }

    private Usuario buscar(UUID id) {
        return usuarios.findById(id).orElseThrow(() -> new NotFoundException("el usuario", id));
    }
}
