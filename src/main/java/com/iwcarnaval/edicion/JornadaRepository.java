package com.iwcarnaval.edicion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link Jornada}. */
public interface JornadaRepository extends JpaRepository<Jornada, UUID> {

    List<Jornada> findByEdicionOrderByFechaAscFaseAsc(Edicion edicion);
}
