package com.iwcarnaval.edicion;

import com.iwcarnaval.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio de aplicación: gestión de ediciones y de su calendario de jornadas
 * (back-office «Ediciones»).
 */
@Service
@Transactional
public class EdicionService {

    private final EdicionRepository ediciones;
    private final JornadaRepository jornadas;

    public EdicionService(EdicionRepository ediciones, JornadaRepository jornadas) {
        this.ediciones = ediciones;
        this.jornadas = jornadas;
    }

    /**
     * Convoca una nueva edición.
     *
     * @param form año, bases y plazo de inscripción
     * @return la edición creada
     * @throws EdicionException si ya existe una edición de ese año
     */
    public EdicionResumen convocar(EdicionForm form) {
        if (ediciones.existsByAnio(form.getAnio())) {
            throw EdicionException.anioDuplicado(form.getAnio());
        }
        PlazoInscripcion plazo = new PlazoInscripcion(form.getInicioInscripcion(), form.getFinInscripcion());
        return EdicionResumen.of(ediciones.save(new Edicion(form.getAnio(), form.getBases(), plazo)));
    }

    /**
     * Cambia las bases de una edición abierta.
     *
     * @param id    edición
     * @param bases nuevo texto
     */
    public EdicionResumen actualizarBases(UUID id, String bases) {
        Edicion edicion = buscar(id);
        edicion.setBases(bases);
        return EdicionResumen.of(edicion);
    }

    /**
     * Cierra la edición: desde ese momento se conserva íntegra, sin cambios posibles.
     *
     * @param id edición
     */
    public void cerrar(UUID id) {
        buscar(id).cerrar();
    }

    /**
     * Añade una jornada al calendario de una edición abierta.
     *
     * @param edicionId edición
     * @param fecha     día de la sesión
     * @param fase      fase del concurso
     * @throws EdicionException si ya existe una jornada igual
     */
    public JornadaResumen crearJornada(UUID edicionId, LocalDate fecha, Fase fase) {
        Edicion edicion = buscar(edicionId);
        boolean repetida = jornadas.findByEdicionOrderByFechaAscFaseAsc(edicion).stream()
                .anyMatch(j -> j.getFecha().equals(fecha) && j.getFase() == fase);
        if (repetida) {
            throw EdicionException.jornadaDuplicada();
        }
        return JornadaResumen.of(jornadas.save(new Jornada(edicion, fecha, fase)));
    }

    /** @return todas las ediciones, de la más reciente a la más antigua */
    @Transactional(readOnly = true)
    public List<EdicionResumen> listar() {
        return ediciones.findAllByOrderByAnioDesc().stream().map(EdicionResumen::of).toList();
    }

    /** @return la edición abierta más reciente, si la hay */
    @Transactional(readOnly = true)
    public Optional<EdicionResumen> enCurso() {
        return ediciones.findFirstByCerradaFalseOrderByAnioDesc().map(EdicionResumen::of);
    }

    /** @return las jornadas de una edición ordenadas por fecha */
    @Transactional(readOnly = true)
    public List<JornadaResumen> jornadasDe(UUID edicionId) {
        return jornadas.findByEdicionOrderByFechaAscFaseAsc(buscar(edicionId)).stream()
                .map(JornadaResumen::of).toList();
    }

    private Edicion buscar(UUID id) {
        return ediciones.findById(id).orElseThrow(() -> new NotFoundException("la edición", id));
    }
}
