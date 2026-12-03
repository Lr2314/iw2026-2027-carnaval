package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.edicion.BasesCoac2026;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de aplicación: componentes de una inscripción (registro con DNI y control de los límites de las bases).
 */
@Service
@Transactional
public class ComponenteService {

    private final InscripcionRepository inscripciones;
    private final PersonaRepository personas;
    private final BasesCoac2026 bases;

    public ComponenteService(InscripcionRepository inscripciones, PersonaRepository personas, BasesCoac2026 bases) {
        this.inscripciones = inscripciones;
        this.personas = personas;
        this.bases = bases;
    }

    /**
     * Añade un componente. Si ya existe una persona con ese DNI o NIE se reutiliza.
     *
     * @param inscripcionId inscripción
     * @param form          datos de la persona, su papel, su cuerda de voz y su instrumento
     * @return el componente creado
     * @throws InscripcionException si falta el DNI, ya es componente o se supera un máximo de las bases
     */
    public ComponenteResumen anadir(UUID inscripcionId, ComponenteForm form) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.asegurarCupo(form.getRol(), bases.reglas(inscripcion.getAgrupacion().getModalidad()));
        Persona persona = buscarOCrear(form);
        return ComponenteResumen.of(new Componente(persona, inscripcion, form.getRol(), form.getCuerdaVoz(),
                form.getInstrumento()));
    }

    /**
     * Quita un componente de la inscripción.
     *
     * @param inscripcionId inscripción
     * @param componenteId  componente a quitar
     */
    public void quitar(UUID inscripcionId, UUID componenteId) {
        Inscripcion inscripcion = buscar(inscripcionId);
        inscripcion.getComponentes().stream()
                .filter(c -> c.getId().equals(componenteId))
                .findFirst()
                .ifPresent(inscripcion::quitarComponente);
    }

    /** @return componentes de una inscripción */
    @Transactional(readOnly = true)
    public List<ComponenteResumen> listar(UUID inscripcionId) {
        return buscar(inscripcionId).getComponentes().stream().map(ComponenteResumen::of).toList();
    }

    private Persona buscarOCrear(ComponenteForm form) {
        Persona nueva = new Persona(form.getNombre(), form.getApellidos());
        nueva.setDni(form.getDni());                       // valida la letra de control
        if (nueva.getDni() == null) {
            throw InscripcionException.componenteSinDni(nueva.nombreCompleto());
        }
        return personas.findByDni(nueva.getDni()).orElseGet(() -> personas.save(nueva));
    }

    private Inscripcion buscar(UUID id) {
        return inscripciones.findById(id).orElseThrow(() -> new NotFoundException("la inscripción", id));
    }
}
