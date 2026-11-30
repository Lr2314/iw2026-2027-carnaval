package com.iwcarnaval.agrupacion;

import com.iwcarnaval.edicion.Edicion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Acceso a datos de {@link Inscripcion}. */
public interface InscripcionRepository extends JpaRepository<Inscripcion, UUID> {

    List<Inscripcion> findByEdicionOrderByNombreEnEdicionAsc(Edicion edicion);

    List<Inscripcion> findByAgrupacionOrderByEdicionAnioDesc(Agrupacion agrupacion);

    Optional<Inscripcion> findByEdicionAndAgrupacion(Edicion edicion, Agrupacion agrupacion);

    boolean existsByEdicionAndAgrupacion(Edicion edicion, Agrupacion agrupacion);
}
