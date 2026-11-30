package com.iwcarnaval.actuacion;

import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.Jornada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

/** Acceso a datos de {@link Actuacion}. */
public interface ActuacionRepository extends JpaRepository<Actuacion, UUID> {

    List<Actuacion> findByJornadaOrderByOrdenActuacionAsc(Jornada jornada);

    List<Actuacion> findByInscripcion(Inscripcion inscripcion);

    List<Actuacion> findByPiezasContaining(PiezaMusical pieza);

    boolean existsByJornadaAndInscripcion(Jornada jornada, Inscripcion inscripcion);

    /** Todas las actuaciones de una edición. */
    @Query("select a from Actuacion a where a.jornada.edicion = :edicion "
            + "order by a.jornada.fecha, a.ordenActuacion")
    List<Actuacion> findByEdicion(Edicion edicion);
}
