package com.iwcarnaval.actuacion;

import com.iwcarnaval.edicion.BasesCoac2026;
import org.springframework.stereotype.Component;

/** Convierte {@link Actuacion} en {@link ActuacionResumen}, calculando lo que falta del repertorio según las bases. */
@Component
public class ActuacionMapper {

    private final BasesCoac2026 bases;

    public ActuacionMapper(BasesCoac2026 bases) {
        this.bases = bases;
    }

    /** Debe llamarse dentro de la transacción del servicio (recorre asociaciones). */
    public ActuacionResumen resumen(Actuacion a) {
        var agrupacion = a.getInscripcion().getAgrupacion();
        return new ActuacionResumen(a.getId(), a.getInscripcion().getId(), agrupacion.getId(),
                a.getInscripcion().getNombreEnEdicion(), agrupacion.getModalidad(), a.getEdicion().getAnio(),
                a.getJornada().getFecha(), a.getJornada().getFase(), a.getOrdenActuacion().orElse(null),
                a.getMinutosMontaje().orElse(null), a.getMinutosActuacion().orElse(null),
                a.getPuntuaciones().size(), a.getPuntuacionTotal().orElse(null),
                a.getPiezas().stream().map(PiezaMusical::getTitulo).sorted().toList(),
                a.faltantesRepertorio(bases.reglas(agrupacion.getModalidad())));
    }
}
