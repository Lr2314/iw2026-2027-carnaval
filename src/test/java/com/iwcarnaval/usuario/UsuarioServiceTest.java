package com.iwcarnaval.usuario;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Regla de seguridad: un administrador no puede desactivarse ni desactivar a otros administradores. */
class UsuarioServiceTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final UsuarioService servicio = new UsuarioService(usuarios, mock(PasswordEncoder.class));

    private Usuario cuenta(String nombre, Rol rol) {
        Usuario usuario = new Usuario(nombre, "hash", rol);
        when(usuarios.findById(usuario.getId())).thenReturn(Optional.of(usuario));
        return usuario;
    }

    @Test
    void unAdministradorNoPuedeDesactivarseASiMismo() {
        Usuario admin = cuenta("admin", Rol.MUNICIPAL);
        assertThatThrownBy(() -> servicio.desactivar(admin.getId(), "admin"))
                .isInstanceOf(UsuarioException.class).hasMessageContaining("propia cuenta");
        assertThat(admin.isActivo()).isTrue();
    }

    @Test
    void unAdministradorNoPuedeDesactivarAOtroAdministrador() {
        Usuario otro = cuenta("otro-admin", Rol.MUNICIPAL);
        assertThatThrownBy(() -> servicio.desactivar(otro.getId(), "admin"))
                .isInstanceOf(UsuarioException.class).hasMessageContaining("administrador");
        assertThat(otro.isActivo()).isTrue();
    }

    @Test
    void sePuedeDesactivarAJuradoYAgrupacion() {
        Usuario jurado = cuenta("jurado1", Rol.JURADO);
        Usuario agrupacion = cuenta("agrupacion1", Rol.AGRUPACION);
        servicio.desactivar(jurado.getId(), "admin");
        servicio.desactivar(agrupacion.getId(), "admin");
        assertThat(jurado.isActivo()).isFalse();
        assertThat(agrupacion.isActivo()).isFalse();
    }

    @Test
    void sePuedeReactivarUnaCuenta() {
        Usuario jurado = cuenta("jurado1", Rol.JURADO);
        servicio.desactivar(jurado.getId(), "admin");
        servicio.activar(jurado.getId());
        assertThat(jurado.isActivo()).isTrue();
    }
}
