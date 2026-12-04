package com.iwcarnaval.jurado;

import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.agrupacion.PersonaRepository;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import com.iwcarnaval.usuario.UsuarioRepository;
import com.iwcarnaval.usuario.UsuarioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio de aplicación: gestión del jurado (requisito funcional 4).
 *
 * <p>Dar de alta un jurado es una operación «todo o nada»: crea la persona, la cuenta de acceso
 * y el jurado en una sola transacción.</p>
 */
@Service
@Transactional
public class JuradoService {

    private final JuradoRepository jurados;
    private final PersonaRepository personas;
    private final UsuarioRepository usuarios;
    private final UsuarioService usuarioService;

    public JuradoService(JuradoRepository jurados, PersonaRepository personas, UsuarioRepository usuarios,
                         UsuarioService usuarioService) {
        this.jurados = jurados;
        this.personas = personas;
        this.usuarios = usuarios;
        this.usuarioService = usuarioService;
    }

    /**
     * Da de alta a un miembro del jurado con su cuenta de acceso.
     *
     * @param form datos de la persona y de la cuenta
     * @return el jurado creado
     */
    public JuradoResumen alta(JuradoForm form) {
        Usuario usuario = usuarioService.crear(form.getUsername(), form.getPassword(), Rol.JURADO, form.getEmail());
        Persona persona = personas.save(new Persona(form.getNombre(), form.getApellidos()));
        return JuradoResumen.of(jurados.save(new Jurado(persona, usuario, form.getEspecialidad())));
    }

    /** @return todos los miembros del jurado */
    @Transactional(readOnly = true)
    public List<JuradoResumen> listar() {
        return jurados.findAllByOrderByPersonaApellidosAsc().stream().map(JuradoResumen::of).toList();
    }

    /**
     * @param username nombre de usuario con el que ha iniciado sesión
     * @return el jurado asociado a esa cuenta, si existe
     */
    @Transactional(readOnly = true)
    public Optional<JuradoResumen> deUsuario(String username) {
        return usuarios.findByUsername(username).flatMap(jurados::findByUsuario).map(JuradoResumen::of);
    }
}
