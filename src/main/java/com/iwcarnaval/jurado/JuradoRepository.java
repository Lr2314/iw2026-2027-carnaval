package com.iwcarnaval.jurado;

import com.iwcarnaval.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Acceso a datos de {@link Jurado}. */
public interface JuradoRepository extends JpaRepository<Jurado, UUID> {

    Optional<Jurado> findByUsuario(Usuario usuario);

    List<Jurado> findAllByOrderByPersonaApellidosAsc();
}
