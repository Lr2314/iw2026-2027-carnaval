package com.iwcarnaval.actuacion;

import com.iwcarnaval.TestDatos;
import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionException;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.edicion.JornadaRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static com.iwcarnaval.TestDatos.BASES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Prueba de {@link SorteoService} sin Spring, con un generador aleatorio de semilla fija. */
class SorteoServiceTest {

    private final ActuacionRepository actuaciones = mock(ActuacionRepository.class);
    private final JornadaRepository jornadas = mock(JornadaRepository.class);
    private final InscripcionRepository inscripciones = mock(InscripcionRepository.class);
    private final ActuacionMapper mapper = new ActuacionMapper(BASES);

    private final Edicion edicion = TestDatos.edicion();
    private final Jornada jornada = new Jornada(edicion, LocalDate.of(2027, 2, 6), Fase.PRELIMINAR);

    private SorteoService servicio(long semilla) {
        return new SorteoService(actuaciones, jornadas, inscripciones, new Random(semilla), mapper);
    }

    private List<Actuacion> cuatroActuaciones() {
        List<Actuacion> lista = new ArrayList<>();
        for (String nombre : List.of("A", "B", "C", "D")) {
            lista.add(new Actuacion(jornada, TestDatos.completa(edicion, TestDatos.agrupacion(nombre, Modalidad.CORO))));
        }
        return lista;
    }

    @Test
    void sortearAsignaTodasLasPosicionesSinRepetir() {
        List<Actuacion> lista = cuatroActuaciones();
        when(jornadas.findById(jornada.getId())).thenReturn(Optional.of(jornada));
        when(actuaciones.findByJornadaOrderByOrdenActuacionAsc(jornada)).thenReturn(lista);

        List<ActuacionResumen> resultado = servicio(42).sortear(jornada.getId());

        assertThat(resultado).extracting(ActuacionResumen::orden).containsExactlyInAnyOrder(1, 2, 3, 4);
    }

    @Test
    void elSorteoEsReproducibleConLaMismaSemilla() {
        List<Actuacion> primera = cuatroActuaciones();
        when(jornadas.findById(jornada.getId())).thenReturn(Optional.of(jornada));
        when(actuaciones.findByJornadaOrderByOrdenActuacionAsc(jornada)).thenReturn(primera);
        servicio(7).sortear(jornada.getId());
        List<String> ordenUno = nombresPorOrden(primera);

        List<Actuacion> segunda = new ArrayList<>();
        primera.forEach(a -> segunda.add(new Actuacion(jornada, a.getInscripcion())));
        when(actuaciones.findByJornadaOrderByOrdenActuacionAsc(jornada)).thenReturn(segunda);
        servicio(7).sortear(jornada.getId());

        assertThat(nombresPorOrden(segunda)).isEqualTo(ordenUno);
    }

    @Test
    void noSeProgramaDosVecesLaMismaAgrupacionEnUnaJornada() {
        Inscripcion inscripcion = TestDatos.completa(edicion, TestDatos.agrupacion("A", Modalidad.CORO));
        when(jornadas.findById(jornada.getId())).thenReturn(Optional.of(jornada));
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));
        when(actuaciones.existsByJornadaAndInscripcion(jornada, inscripcion)).thenReturn(true);

        assertThatThrownBy(() -> servicio(1).programar(jornada.getId(), inscripcion.getId()))
                .isInstanceOf(ActuacionException.class).hasMessageContaining("ya actúa");
        verify(actuaciones, never()).save(any());
    }

    @Test
    void noSeProgramaSiElProyectoSeEntregoFueraDePlazo() {
        Agrupacion agrupacion = TestDatos.agrupacion("A", Modalidad.CORO);
        Inscripcion inscripcion = TestDatos.completa(edicion, agrupacion);
        inscripcion.registrarProyecto(LocalDate.of(2027, 2, 1), null);   // entregado el 1 de febrero
        when(jornadas.findById(jornada.getId())).thenReturn(Optional.of(jornada));      // actúa el 6 de febrero
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));

        assertThatThrownBy(() -> servicio(1).programar(jornada.getId(), inscripcion.getId()))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("30 días");
    }

    @Test
    void registrarTiemposAplicaElMaximoDeLasBases() {
        Actuacion actuacion = new Actuacion(jornada, TestDatos.completa(edicion, TestDatos.agrupacion("A", Modalidad.CORO)));
        when(actuaciones.findById(actuacion.getId())).thenReturn(Optional.of(actuacion));

        assertThat(servicio(1).registrarTiempos(actuacion.getId(), 10, 30).minutosActuacion()).isEqualTo(30);
        assertThatThrownBy(() -> servicio(1).registrarTiempos(actuacion.getId(), 20, 30))
                .isInstanceOf(ActuacionException.class);
    }

    private static List<String> nombresPorOrden(List<Actuacion> lista) {
        return lista.stream().sorted(Comparator.comparing(a -> a.getOrdenActuacion().orElseThrow()))
                .map(a -> a.getInscripcion().getNombreEnEdicion()).toList();
    }
}
