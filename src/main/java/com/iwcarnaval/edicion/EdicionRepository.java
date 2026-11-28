package com.iwcarnaval.edicion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Acceso a datos de {@link Edicion}. */
public interface EdicionRepository extends JpaRepository<Edicion, UUID> {

    Optional<Edicion> findByAnio(int anio);

    boolean existsByAnio(int anio);

    List<Edicion> findAllByOrderByAnioDesc();

    /** La edición abierta más reciente: la «edición en curso». */
    Optional<Edicion> findFirstByCerradaFalseOrderByAnioDesc();
}
