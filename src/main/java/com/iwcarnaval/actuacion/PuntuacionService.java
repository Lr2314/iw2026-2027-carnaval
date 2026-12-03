package com.iwcarnaval.actuacion;

import com.iwcarnaval.common.Nota;
import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import com.iwcarnaval.jurado.Jurado;
import com.iwcarnaval.jurado.JuradoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Servicio de aplicación: registro de puntuaciones del jurado (requisito «Registrar puntuaciones»).
 *
 * <p>Las reglas (un jurado puntúa una vez, edición abierta, nota válida) las protegen
 * {@link Actuacion} y {@link Nota}; el servicio comprueba además que el repertorio cumple las bases.</p>
 */
@Service
@Transactional
public class PuntuacionService {

    private final ActuacionRepository actuaciones;
    private final JuradoRepository jurados;
    private final EdicionRepository ediciones;
    private final ActuacionMapper mapper;
    private final BasesCoac2026 bases;

    public PuntuacionService(ActuacionRepository actuaciones, JuradoRepository jurados,
                             EdicionRepository ediciones, ActuacionMapper mapper, BasesCoac2026 bases) {
        this.actuaciones = actuaciones;
        this.jurados = jurados;
        this.ediciones = ediciones;
        this.mapper = mapper;
        this.bases = bases;
    }

    /**
     * Un miembro del jurado puntúa una actuación.
     *
     * @param actuacionId   actuación que se puntúa
     * @param juradoId      jurado que puntúa
     * @param nota          nota entre 0 y 10
     * @param observaciones comentario opcional
     * @return la actuación con su puntuación total actualizada
     */
    public ActuacionResumen puntuar(UUID actuacionId, UUID juradoId, BigDecimal nota, String observaciones) {
        Actuacion actuacion = actuaciones.findById(actuacionId)
                .orElseThrow(() -> new NotFoundException("la actuación", actuacionId));
        Jurado jurado = jurados.findById(juradoId)
                .orElseThrow(() -> new NotFoundException("el jurado", juradoId));
        var faltantes = actuacion.faltantesRepertorio(
                bases.reglas(actuacion.getInscripcion().getAgrupacion().getModalidad()));
        if (!faltantes.isEmpty()) {
            throw ActuacionException.repertorioIncompleto(faltantes);   // no se puntúa un repertorio incompleto
        }
        actuacion.puntuar(jurado, new Nota(nota), observaciones);
        return mapper.resumen(actuacion);
    }

    /**
     * Notas que un jurado ya ha puesto en una edición (para que su pantalla marque lo pendiente).
     *
     * @param juradoId  jurado
     * @param edicionId edición
     * @return mapa «id de la actuación → nota»
     */
    @Transactional(readOnly = true)
    public Map<UUID, Nota> notasDelJurado(UUID juradoId, UUID edicionId) {
        Edicion edicion = ediciones.findById(edicionId)
                .orElseThrow(() -> new NotFoundException("la edición", edicionId));
        Map<UUID, Nota> notas = new HashMap<>();
        for (Actuacion actuacion : actuaciones.findByEdicion(edicion)) {
            actuacion.getPuntuaciones().stream()
                    .filter(p -> p.getJurado().getId().equals(juradoId))
                    .findFirst()
                    .ifPresent(p -> notas.put(actuacion.getId(), p.getNota()));
        }
        return notas;
    }

    /** @return actuaciones de una edición por fecha y orden de salida */
    @Transactional(readOnly = true)
    public List<ActuacionResumen> deEdicion(UUID edicionId) {
        Edicion edicion = ediciones.findById(edicionId)
                .orElseThrow(() -> new NotFoundException("la edición", edicionId));
        return actuaciones.findByEdicion(edicion).stream().map(mapper::resumen).toList();
    }
}
