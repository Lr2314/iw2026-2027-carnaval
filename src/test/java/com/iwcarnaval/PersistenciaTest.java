package com.iwcarnaval;

import com.iwcarnaval.actuacion.Actuacion;
import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.actuacion.PiezaMusical;
import com.iwcarnaval.actuacion.PiezaMusicalRepository;
import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.AgrupacionRepository;
import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.agrupacion.PersonaRepository;
import com.iwcarnaval.common.Email;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.edicion.JornadaRepository;
import com.iwcarnaval.jurado.Jurado;
import com.iwcarnaval.jurado.JuradoRepository;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import com.iwcarnaval.usuario.UsuarioRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba que el mapeo JPA funciona de extremo a extremo con H2: se guarda un grafo completo, se vacía la
 * caché de Hibernate y se vuelve a leer de la base de datos.
 */
@DataJpaTest
class PersistenciaTest {

    @Autowired EntityManager em;
    @Autowired EdicionRepository ediciones;
    @Autowired JornadaRepository jornadas;
    @Autowired AgrupacionRepository agrupaciones;
    @Autowired PersonaRepository personas;
    @Autowired InscripcionRepository inscripciones;
    @Autowired ActuacionRepository actuaciones;
    @Autowired PiezaMusicalRepository piezas;
    @Autowired UsuarioRepository usuarios;
    @Autowired JuradoRepository jurados;

    @Test
    void guardaYRecuperaElGrafoCompleto() {
        Edicion edicion = ediciones.save(TestDatos.edicion());
        Jornada jornada = jornadas.save(new Jornada(edicion, LocalDate.of(2027, 2, 5), Fase.PRELIMINAR));
        Agrupacion agrupacion = agrupaciones.save(TestDatos.agrupacion("Los Mareantes", Modalidad.CHIRIGOTA));
        agrupacion.setImagenUrl("https://example.org/imagen.jpg");

        Inscripcion inscripcion = inscripciones.save(TestDatos.completa(edicion, agrupacion, personas::save));
        inscripcion.otorgarPremio("1er Premio");

        Usuario usuarioJurado = new Usuario("jurado1", "hash", Rol.JURADO);
        usuarioJurado.setEmail(new Email("jurado@example.com"));
        usuarioJurado = usuarios.save(usuarioJurado);
        Jurado jurado = jurados.save(new Jurado(personas.save(new Persona("Luis", "Gil")), usuarioJurado, "letra"));

        Persona autor = personas.save(TestDatos.persona());
        PiezaMusical pasodoble = new PiezaMusical("Al Gaditano", TipoPieza.PASODOBLE, autor);
        pasodoble.setEstribillo("Estribillo de prueba");
        pasodoble.otorgarPremio("Mejor pasodoble");
        piezas.save(pasodoble);

        Actuacion actuacion = new Actuacion(jornada, inscripcion);
        actuacion.asignarOrden(1);
        actuacion.registrarTiempos(10, 30);
        actuacion.agregarPieza(pasodoble);
        actuacion.puntuar(jurado, Nota.de("8.25"), "Bien");
        actuacion = actuaciones.save(actuacion);

        em.flush();
        em.clear();   // fuerza a releer de la base de datos

        Actuacion leida = actuaciones.findById(actuacion.getId()).orElseThrow();
        assertThat(leida.getOrdenActuacion()).contains(1);
        assertThat(leida.getMinutosMontaje()).contains(10);
        assertThat(leida.getPuntuacionTotal()).contains(Nota.de("8.25"));
        assertThat(leida.getPiezas()).extracting(PiezaMusical::getTitulo).containsExactly("Al Gaditano");

        Inscripcion i = leida.getInscripcion();
        assertThat(i.getEstado()).isEqualTo(EstadoInscripcion.INSCRITA);
        assertThat(i.getComponentes()).hasSize(7);
        assertThat(i.getEntidad().nif()).isEqualTo("A58818501");
        assertThat(i.getDocumentacion().resguardoFianza()).isTrue();
        assertThat(i.getRepresentanteLegal()).isNotNull();
        assertThat(i.getAutoresLetra()).hasSize(1);
        assertThat(i.isTienePremio()).isTrue();
        assertThat(i.getDetallePremio()).isEqualTo("1er Premio");
        assertThat(i.getAgrupacion().getImagenUrl()).isEqualTo("https://example.org/imagen.jpg");

        assertThat(piezas.findByTienePremioTrueOrderByTituloAsc()).extracting(PiezaMusical::getEstribillo)
                .containsExactly("Estribillo de prueba");
        assertThat(usuarios.findByUsername("jurado1")).get()
                .extracting(Usuario::getEmail).isEqualTo(new Email("jurado@example.com"));
        assertThat(ediciones.findFirstByCerradaFalseOrderByAnioDesc()).get()
                .extracting(Edicion::getAnio).isEqualTo(2027);
        assertThat(piezas.buscar("apellido")).hasSize(1);
        assertThat(actuaciones.findByEdicion(edicion)).hasSize(1);
    }

    @Test
    void laImagenDeUnaAgrupacionDebeSerUnaUrlHttp() {
        Agrupacion agrupacion = TestDatos.agrupacion("A", Modalidad.CORO);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> agrupacion.setImagenUrl("javascript:alert(1)"))
                .isInstanceOf(IllegalArgumentException.class);
        agrupacion.setImagenUrl("  ");
        assertThat(agrupacion.getImagenUrl()).isNull();
    }
}
