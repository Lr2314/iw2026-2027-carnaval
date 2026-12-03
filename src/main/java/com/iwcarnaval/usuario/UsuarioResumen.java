package com.iwcarnaval.usuario;

import java.util.UUID;

/** DTO: datos de una cuenta para mostrar. Nunca incluye el hash de la contraseña. */
public record UsuarioResumen(UUID id, String username, Rol rol, String email, boolean activo) {

    public static UsuarioResumen of(Usuario u) {
        return new UsuarioResumen(u.getId(), u.getUsername(), u.getRol(),
                u.getEmail() == null ? null : u.getEmail().valor(), u.isActivo());
    }
}
