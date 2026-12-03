package com.iwcarnaval.agrupacion;

import com.iwcarnaval.common.NotFoundException;
import com.iwcarnaval.usuario.Usuario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio de aplicación: mantenimiento de agrupaciones (alta, modificación y consulta).
 *
 * <p>Inyección por constructor (sin {@code @Autowired}); {@code @Transactional} garantiza
 * «todo o nada» en cada operación.</p>
 */
@Service
@Transactional
public class AgrupacionService {

    private final AgrupacionRepository agrupaciones;

    public AgrupacionService(AgrupacionRepository agrupaciones) {
        this.agrupaciones = agrupaciones;
    }

    /**
     * Da de alta una agrupación.
     *
     * @param form datos validados del formulario
     * @return la agrupación creada
     */
    public AgrupacionResumen crear(AgrupacionForm form) {
        Agrupacion agrupacion = new Agrupacion(form.getNombre(), form.getModalidad(),
                form.getLocalidad());
        agrupacion.setImagenUrl(form.getImagenUrl());
        return AgrupacionResumen.of(agrupaciones.save(agrupacion));
    }

    /**
     * Modifica los datos de una agrupación.
     *
     * @param id   identificador de la agrupación
     * @param form nuevos datos
     * @throws NotFoundException si no existe
     */
    public AgrupacionResumen actualizar(UUID id, AgrupacionForm form) {
        Agrupacion agrupacion = buscar(id);
        agrupacion.setNombre(form.getNombre());
        agrupacion.setModalidad(form.getModalidad());
        agrupacion.setImagenUrl(form.getImagenUrl());
        agrupacion.setLocalidad(form.getLocalidad());
        return AgrupacionResumen.of(agrupacion);
    }

    /**
     * Asigna el usuario responsable que gestionará la agrupación.
     *
     * @param id          agrupación
     * @param responsable usuario con rol AGRUPACION
     */
    public void asignarResponsable(UUID id, Usuario responsable) {
        buscar(id).setResponsable(responsable);
    }

    /** @return formulario relleno con los datos actuales de la agrupación (para editar) */
    @Transactional(readOnly = true)
    public AgrupacionForm formulario(UUID id) {
        Agrupacion a = buscar(id);
        AgrupacionForm form = new AgrupacionForm();
        form.setNombre(a.getNombre());
        form.setModalidad(a.getModalidad());
        form.setImagenUrl(a.getImagenUrl());
        form.setLocalidad(a.getLocalidad());
        return form;
    }

    /** @return todas las agrupaciones ordenadas por nombre */
    @Transactional(readOnly = true)
    public List<AgrupacionResumen> listar() {
        return agrupaciones.findAllByOrderByNombreAsc().stream().map(AgrupacionResumen::of).toList();
    }

    /**
     * @param username nombre de usuario del responsable
     * @return la agrupación que gestiona ese usuario, si la hay
     */
    @Transactional(readOnly = true)
    public Optional<AgrupacionResumen> deResponsable(String username) {
        return agrupaciones.findByResponsableUsername(username).map(AgrupacionResumen::of);
    }

    private Agrupacion buscar(UUID id) {
        return agrupaciones.findById(id).orElseThrow(() -> new NotFoundException("la agrupación", id));
    }
}
