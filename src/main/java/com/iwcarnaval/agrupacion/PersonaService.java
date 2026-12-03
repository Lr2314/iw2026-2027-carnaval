package com.iwcarnaval.agrupacion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Servicio de aplicación: alta y consulta de personas (cargos, autoría y componentes). */
@Service
@Transactional
public class PersonaService {

    private final PersonaRepository personas;

    public PersonaService(PersonaRepository personas) {
        this.personas = personas;
    }

    /**
     * Da de alta una persona. Si se indica un DNI o NIE y ya existe, se devuelve la existente.
     *
     * @param form datos de la persona
     * @return la persona creada o la ya existente con ese documento
     */
    public PersonaResumen crear(PersonaForm form) {
        Persona nueva = new Persona(form.getNombre(), form.getApellidos());
        nueva.setDni(form.getDni());
        if (nueva.getDni() != null) {
            return personas.findByDni(nueva.getDni()).map(PersonaResumen::of)
                    .orElseGet(() -> PersonaResumen.of(personas.save(nueva)));
        }
        return PersonaResumen.of(personas.save(nueva));
    }

    /** @return todas las personas por apellidos */
    @Transactional(readOnly = true)
    public List<PersonaResumen> listar() {
        return personas.findAllByOrderByApellidosAscNombreAsc().stream().map(PersonaResumen::of).toList();
    }
}
