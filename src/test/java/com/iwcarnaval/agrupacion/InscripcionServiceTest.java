package com.iwcarnaval.agrupacion;

import com.iwcarnaval.TestDatos;
import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.common.Email;
import com.iwcarnaval.common.Notificador;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import com.iwcarnaval.edicion.PlazoCerradoException;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static com.iwcarnaval.TestDatos.BASES;
import static com.iwcarnaval.TestDatos.HOY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Prueba de {@link InscripcionService} sin Spring: los colaboradores son dobles de Mockito que se pasan por el
 * constructor y el reloj es fijo.
 */
class InscripcionServiceTest {

    private final InscripcionRepository inscripciones = mock(InscripcionRepository.class);
    private final AgrupacionRepository agrupaciones = mock(AgrupacionRepository.class);
    private final EdicionRepository ediciones = mock(EdicionRepository.class);
    private final PersonaRepository personas = mock(PersonaRepository.class);
    private final ActuacionRepository actuaciones = mock(ActuacionRepository.class);
    private final PasarelaPago pasarela = mock(PasarelaPago.class);
    private final Notificador notificador = mock(Notificador.class);
    private final ZoneId zona = ZoneId.of("Europe/Madrid");
    private final Clock reloj = Clock.fixed(HOY.atStartOfDay(zona).toInstant(), zona);

    private final Edicion edicion = TestDatos.edicion();
    private final Agrupacion chirigota = TestDatos.agrupacion("Los Mareantes", Modalidad.CHIRIGOTA);
    private final Agrupacion cuarteto = TestDatos.agrupacion("Cuarteto de la Viña", Modalidad.CUARTETO);
    private InscripcionService servicio;

    @BeforeEach
    void preparar() {
        servicio = servicio(reloj);
        when(agrupaciones.findById(chirigota.getId())).thenReturn(Optional.of(chirigota));
        when(agrupaciones.findById(cuarteto.getId())).thenReturn(Optional.of(cuarteto));
        when(ediciones.findById(edicion.getId())).thenReturn(Optional.of(edicion));
        when(inscripciones.save(any(Inscripcion.class))).thenAnswer(i -> i.getArgument(0));
        when(actuaciones.findByInscripcion(any())).thenReturn(List.of());
    }

    private InscripcionService servicio(Clock reloj) {
        return new InscripcionService(inscripciones, agrupaciones, ediciones, personas, actuaciones, pasarela,
                notificador, BASES, reloj);
    }

    @Test
    void laFianzaDependeDeLaModalidad() {
        assertThat(servicio.inscribir(chirigota.getId(), edicion.getId()).fianza()).isEqualByComparingTo("300.00");
        assertThat(servicio.inscribir(cuarteto.getId(), edicion.getId()).fianza()).isEqualByComparingTo("150.00");
    }

    @Test
    void inscribirCreaUnBorradorConLaFechaDelReloj() {
        InscripcionResumen resultado = servicio.inscribir(chirigota.getId(), edicion.getId());
        assertThat(resultado.estado()).isEqualTo(EstadoInscripcion.BORRADOR);
        assertThat(resultado.fechaInscripcion()).isEqualTo(HOY);
    }

    @Test
    void noSeInscribeDosVecesLaMismaAgrupacion() {
        when(inscripciones.existsByEdicionAndAgrupacion(edicion, chirigota)).thenReturn(true);
        assertThatThrownBy(() -> servicio.inscribir(chirigota.getId(), edicion.getId()))
                .isInstanceOf(InscripcionException.class).hasMessageContaining("ya está inscrita");
        verify(inscripciones, never()).save(any());
    }

    @Test
    void fueraDePlazoSeRechaza() {
        Clock tarde = Clock.fixed(Instant.parse("2027-03-01T10:00:00Z"), ZoneId.of("UTC"));
        assertThatThrownBy(() -> servicio(tarde).inscribir(chirigota.getId(), edicion.getId()))
                .isInstanceOf(PlazoCerradoException.class);
    }

    @Test
    void pagarLaFianzaCobraRegistraElResguardoYAvisaAlResponsable() {
        Usuario responsable = new Usuario("mareantes", "hash", Rol.AGRUPACION);
        responsable.setEmail(new Email("mareantes@example.com"));
        chirigota.setResponsable(responsable);
        Inscripcion inscripcion = new Inscripcion(edicion, chirigota, BASES.fianza(Modalidad.CHIRIGOTA), HOY);
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));

        servicio.pagarFianza(inscripcion.getId());

        assertThat(inscripcion.getDocumentacion().resguardoFianza()).isTrue();
        verify(pasarela).cobrarFianza(inscripcion.getId(), inscripcion.getFianza());
        verify(notificador).enviar(eq("mareantes@example.com"), anyString(), anyString());
    }

    @Test
    void presentarUnaInscripcionIncompletaDevuelveLosProblemas() {
        Inscripcion inscripcion = new Inscripcion(edicion, chirigota, BASES.fianza(Modalidad.CHIRIGOTA), HOY);
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));

        assertThatThrownBy(() -> servicio.presentar(inscripcion.getId()))
                .isInstanceOfSatisfying(InscripcionException.class, e -> assertThat(e.getProblemas()).isNotEmpty());
        assertThat(inscripcion.getEstado()).isEqualTo(EstadoInscripcion.BORRADOR);
    }

    @Test
    void presentarUnaInscripcionCompletaLaDejaInscritaYAvisa() {
        Usuario responsable = new Usuario("mareantes", "hash", Rol.AGRUPACION);
        responsable.setEmail(new Email("mareantes@example.com"));
        chirigota.setResponsable(responsable);
        Inscripcion inscripcion = TestDatos.completaSinPresentar(edicion, chirigota, p -> p);
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));

        assertThat(servicio.presentar(inscripcion.getId()).estado()).isEqualTo(EstadoInscripcion.INSCRITA);
        verify(notificador).enviar(eq("mareantes@example.com"), anyString(), anyString());
    }

    @Test
    void elDetalleIncluyeLaListaDeComprobacion() {
        Inscripcion inscripcion = new Inscripcion(edicion, chirigota, BASES.fianza(Modalidad.CHIRIGOTA), HOY);
        when(inscripciones.findById(inscripcion.getId())).thenReturn(Optional.of(inscripcion));
        InscripcionDetalle detalle = servicio.detalle(inscripcion.getId());
        assertThat(detalle.problemas()).isNotEmpty();
        assertThat(detalle.reglas().maxComponentes()).isEqualTo(12);
        assertThat(detalle.editable()).isTrue();
    }
}
