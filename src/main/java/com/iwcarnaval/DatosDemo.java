package com.iwcarnaval;

import com.iwcarnaval.actuacion.Actuacion;
import com.iwcarnaval.actuacion.ActuacionRepository;
import com.iwcarnaval.actuacion.PiezaMusical;
import com.iwcarnaval.actuacion.PiezaMusicalRepository;
import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.AgrupacionRepository;
import com.iwcarnaval.agrupacion.Componente;
import com.iwcarnaval.agrupacion.CuerdaVoz;
import com.iwcarnaval.agrupacion.DocumentacionInscripcion;
import com.iwcarnaval.agrupacion.EntidadPresentadora;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.InscripcionRepository;
import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.agrupacion.PersonaRepository;
import com.iwcarnaval.agrupacion.RolComponente;
import com.iwcarnaval.common.Email;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.EdicionRepository;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.edicion.Jornada;
import com.iwcarnaval.edicion.JornadaRepository;
import com.iwcarnaval.edicion.PlazoInscripcion;
import com.iwcarnaval.edicion.ReglasModalidad;
import com.iwcarnaval.jurado.Jurado;
import com.iwcarnaval.jurado.JuradoRepository;
import com.iwcarnaval.usuario.Rol;
import com.iwcarnaval.usuario.Usuario;
import com.iwcarnaval.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Datos de demostración (perfiles {@code dev} y {@code demo}): se cargan al arrancar, cuando el contenedor
 * ya está listo, solo si la base de datos está vacía. Todos los nombres, letras y documentos son ficticios.
 *
 * <p>Incluye dos ediciones históricas cerradas (con resultados y premios) y una edición en curso con
 * inscripciones en distintos estados, para poder probar todas las funcionalidades.</p>
 *
 * <p><b>Cuentas de demostración</b> (cambiar o borrar antes de un uso real):
 * {@code admin / admin1234}, {@code jurado1 / jurado1234}, {@code jurado2 / jurado2234},
 * {@code losmareantes / agrupacion1234}.</p>
 */
@Component
@Profile({"dev", "demo"})
public class DatosDemo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatosDemo.class);

    private static final String[] NOMBRES = {"Antonio", "Manuel", "Francisco", "José", "Juan", "Pedro", "Rafael",
            "Miguel", "Carlos", "Pablo", "Lucía", "Carmen", "María", "Rocío", "Marta", "Elena", "Paula", "Ana",
            "Sara", "Laura", "Ángel", "Diego", "Álvaro", "Javier"};
    private static final String[] APELLIDOS = {"García", "Ramos", "Moreno", "Jiménez", "Romero", "Navarro",
            "Gil", "Vega", "Soto", "Cano", "Molina", "Ortega", "Delgado", "Castro", "Ruiz", "Herrera", "Medina",
            "Luna", "Reyes", "Fernández", "Silva", "Marín", "Pérez", "Santos"};
    private static final Map<TipoPieza, List<String>> TITULOS = Map.of(
            TipoPieza.PRESENTACION, List.of("Zarpando", "A la luz del faro", "Cuando suena la caracola", "Bajo la bandera"),
            TipoPieza.PASODOBLE, List.of("Al mar de mi calle", "La brisa y el tiempo", "Santa Maria del adoquín",
                    "Vuelve la marea", "Dos balcones y un canto", "Puerta de Tierra"),
            TipoPieza.TANGO, List.of("Tango del muelle", "Tango de la última luz", "Tango de las sirenas"),
            TipoPieza.CUPLE, List.of("El vecino del tercero", "La comunidad de vecinos", "El pregonero", "El cambio de hora",
                    "La cola de la bañera", "El grupo de mensajes"),
            TipoPieza.POPURRI, List.of("Popurrí de la caleta", "Popurrí de las azoteas", "Popurrí del mercado"),
            TipoPieza.PARODIA, List.of("La parodia del faro", "La parodia de la lonja"),
            TipoPieza.TEMA_LIBRE, List.of("Tema libre del taller"));
    private static final List<String> LETRAS = List.of(
            "Al mar de mi calle le canto bajito,\nque suba la marea y me lleve a mi gente,\nque en esta ciudad hasta el viento es poeta\ny el sol se despide con letra decente.",
            "Siempre hay una azotea que mira de frente\nal cielo que nunca nos cobra la entrada,\ny abajo, en la plaza, la risa es corriente\ny nadie se acuerda de la madrugada.",
            "Dicen que la sal se pega a los versos\ny yo, que la llevo desde que nací,\nle debo a esta orilla mis mejores rimas\ny el miedo a decirlas fuera de aquí.",
            "Pregona el pregonero lo que nadie escucha\ny todos lo repiten al salir del bar;\nasí se hace historia en mi tierra chica:\nsin querer, sin prisa y a ritmo de mar.");

    private final UsuarioRepository usuarios;
    private final PersonaRepository personas;
    private final AgrupacionRepository agrupaciones;
    private final EdicionRepository ediciones;
    private final JornadaRepository jornadas;
    private final InscripcionRepository inscripciones;
    private final ActuacionRepository actuaciones;
    private final PiezaMusicalRepository piezas;
    private final JuradoRepository jurados;
    private final PasswordEncoder encoder;
    private final BasesCoac2026 bases;
    private final Clock clock;

    private int contadorPersonas = 0;
    private int contadorPiezas = 0;

    public DatosDemo(UsuarioRepository usuarios, PersonaRepository personas, AgrupacionRepository agrupaciones,
                     EdicionRepository ediciones, JornadaRepository jornadas, InscripcionRepository inscripciones,
                     ActuacionRepository actuaciones, PiezaMusicalRepository piezas, JuradoRepository jurados,
                     PasswordEncoder encoder, BasesCoac2026 bases, Clock clock) {
        this.usuarios = usuarios;
        this.personas = personas;
        this.agrupaciones = agrupaciones;
        this.ediciones = ediciones;
        this.jornadas = jornadas;
        this.inscripciones = inscripciones;
        this.actuaciones = actuaciones;
        this.piezas = piezas;
        this.jurados = jurados;
        this.encoder = encoder;
        this.bases = bases;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarios.count() > 0) {
            log.info("Ya hay datos: no se cargan los de demostración");
            return;
        }
        LocalDate hoy = LocalDate.now(clock);
        int anioActual = hoy.getYear() + 1;     // el concurso del próximo invierno

        usuarios.save(cuenta("admin", "admin1234", Rol.MUNICIPAL, "admin@ayuntamiento.example"));
        Jurado jurado1 = jurado("Marta", "Ramos Silva", "Letra", cuenta("jurado1", "jurado1234", Rol.JURADO, "jurado1@example.com"));
        Jurado jurado2 = jurado("Pablo", "Soto Vega", "Música", cuenta("jurado2", "jurado2234", Rol.JURADO, "jurado2@example.com"));
        Usuario responsable = cuenta("losmareantes", "agrupacion1234", Rol.AGRUPACION, "mareantes@example.com");
        usuarios.save(responsable);

        Agrupacion mareantes = agrupacion("Los Mareantes", Modalidad.CHIRIGOTA, "Cádiz");
        mareantes.setResponsable(responsable);
        Agrupacion salineros = agrupacion("Los Salineros", Modalidad.CHIRIGOTA, "San Fernando");
        Agrupacion faroleros = agrupacion("Los Faroleros", Modalidad.CHIRIGOTA, "Puerto Real");
        Agrupacion caleta = agrupacion("La Caleta Eterna", Modalidad.COMPARSA, "Cádiz");
        Agrupacion altaMar = agrupacion("Alta Mar", Modalidad.COMPARSA, "Chiclana");
        Agrupacion lonja = agrupacion("La Lonja del Alba", Modalidad.COMPARSA, "Cádiz");
        Agrupacion puerta = agrupacion("Coro Puerta de Tierra", Modalidad.CORO, "Cádiz");
        Agrupacion torres = agrupacion("Coro Tres Torres", Modalidad.CORO, "El Puerto de Santa María");
        Agrupacion vina = agrupacion("Cuarteto de la Viña", Modalidad.CUARTETO, "Cádiz");
        Agrupacion vientos = agrupacion("Los Cuatro Vientos", Modalidad.CUARTETO, "Jerez de la Frontera");

        List<Persona> autores = List.of(persona(), persona(), persona(), persona(), persona(), persona());
        List<Agrupacion> todas = List.of(mareantes, salineros, faroleros, caleta, altaMar, lonja, puerta, torres, vina, vientos);

        historica(anioActual - 2, hoy, todas, autores, List.of(jurado1, jurado2));
        historica(anioActual - 1, hoy, todas.subList(0, 9), autores, List.of(jurado1, jurado2));
        enCurso(anioActual, hoy, List.of(mareantes, caleta, salineros, puerta, vina), altaMar, faroleros, autores);
        log.info("Datos de demostración cargados (edición en curso: {})", anioActual);
    }

    // ------------------------------------------------------------------ ediciones

    private void historica(int anio, LocalDate hoy, List<Agrupacion> participantes, List<Persona> autores,
                           List<Jurado> jurado) {
        Edicion edicion = ediciones.save(new Edicion(anio, "Bases del concurso " + anio,
                new PlazoInscripcion(LocalDate.of(anio - 1, 10, 1), LocalDate.of(anio, 1, 5))));
        Jornada jornada = jornadas.save(new Jornada(edicion, LocalDate.of(anio, 1, 10), Fase.PRELIMINAR));
        List<Actuacion> lista = new ArrayList<>();
        int orden = 1;
        for (Agrupacion agrupacion : participantes) {
            Inscripcion inscripcion = inscripcionCompleta(edicion, agrupacion, LocalDate.of(anio - 1, 11, 2 + orden), autores);
            Actuacion actuacion = new Actuacion(jornada, inscripcion);
            actuacion.asignarOrden(orden);
            actuacion.registrarTiempos(8 + orden % 4, 28 + orden % 5);
            repertorio(actuacion, agrupacion.getModalidad(), autores);
            for (int j = 0; j < jurado.size(); j++) {
                BigDecimal nota = new BigDecimal(70 + (orden * 37 + anio * 3 + j * 11) % 28).movePointLeft(1);
                actuacion.puntuar(jurado.get(j), new Nota(nota), null);
            }
            lista.add(actuaciones.save(actuacion));
            orden++;
        }
        for (Modalidad modalidad : Modalidad.values()) {
            List<Actuacion> ordenadas = lista.stream()
                    .filter(a -> a.getInscripcion().getAgrupacion().getModalidad() == modalidad)
                    .sorted(Comparator.comparing((Actuacion a) -> a.getPuntuacionTotal().orElseThrow()).reversed())
                    .toList();
            if (!ordenadas.isEmpty()) {
                ordenadas.get(0).getInscripcion().otorgarPremio("1er Premio");
            }
            if (ordenadas.size() > 2) {
                ordenadas.get(1).getInscripcion().otorgarPremio("2º Premio");
            }
        }
        lista.stream().filter(a -> a.getInscripcion().getAgrupacion().getModalidad() == Modalidad.COMPARSA)
                .max(Comparator.comparing((Actuacion a) -> a.getPuntuacionTotal().orElseThrow()))
                .ifPresent(a -> a.getInscripcion().otorgarPremio("Aguja de Oro"));
        lista.stream().flatMap(a -> a.getPiezas().stream()).filter(p -> p.getTipo() == TipoPieza.PASODOBLE).findFirst()
                .ifPresent(p -> p.otorgarPremio("Mejor pasodoble " + anio));
        edicion.cerrar();   // la edición se conserva íntegra
    }

    private void enCurso(int anio, LocalDate hoy, List<Agrupacion> inscritas, Agrupacion borrador,
                         Agrupacion subsanacion, List<Persona> autores) {
        Edicion edicion = ediciones.save(new Edicion(anio,
                "Bases del concurso " + anio + ": inscripciones abiertas para todas las modalidades de adultos.",
                new PlazoInscripcion(hoy.minusDays(30), hoy.plusDays(60))));
        Jornada p1 = jornadas.save(new Jornada(edicion, LocalDate.of(anio, 1, 8), Fase.PRELIMINAR));
        Jornada p2 = jornadas.save(new Jornada(edicion, LocalDate.of(anio, 1, 9), Fase.PRELIMINAR));
        jornadas.save(new Jornada(edicion, LocalDate.of(anio, 1, 24), Fase.CUARTOS));
        jornadas.save(new Jornada(edicion, LocalDate.of(anio, 2, 1), Fase.SEMIFINAL));
        jornadas.save(new Jornada(edicion, LocalDate.of(anio, 2, 5), Fase.FINAL));

        int i = 0;
        for (Agrupacion agrupacion : inscritas) {
            Inscripcion inscripcion = inscripcionCompleta(edicion, agrupacion, hoy.minusDays(20 - i), autores);
            inscripcion.registrarProyecto(hoy.minusDays(5), null);
            Actuacion actuacion = new Actuacion(i < 3 ? p1 : p2, inscripcion);
            actuacion.asignarOrden(i < 3 ? i + 1 : i - 2);
            if (i == 0) {                                   // repertorio completo en la primera, incompleto en el resto
                repertorio(actuacion, agrupacion.getModalidad(), autores);
                actuacion.registrarTiempos(10, 30);
            }
            actuaciones.save(actuacion);
            i++;
        }
        // Borrador: datos a medias
        Inscripcion enBorrador = inscripciones.save(new Inscripcion(edicion, borrador,
                bases.fianza(borrador.getModalidad()), hoy.minusDays(2)));
        enBorrador.setEntidad(new EntidadPresentadora("Asociación Cultural Alta Mar", null, true, false));
        for (int k = 0; k < 5; k++) {
            new Componente(personaConDni(), enBorrador, RolComponente.INTERPRETE, CuerdaVoz.values()[k % 2], null);
        }
        // Subsanación pendiente: estaba completa y la organización pide corregir algo
        Inscripcion enSubsanacion = inscripcionCompleta(edicion, subsanacion, hoy.minusDays(12), autores);
        enSubsanacion.solicitarSubsanacion("El boletín de inscripción presenta un error en la dirección de la entidad");
    }

    // ------------------------------------------------------------------ piezas del puzle

    /** Crea una inscripción que cumple todas las bases de su modalidad y la presenta. */
    private Inscripcion inscripcionCompleta(Edicion edicion, Agrupacion agrupacion, LocalDate fecha,
                                            List<Persona> autores) {
        ReglasModalidad reglas = bases.reglas(agrupacion.getModalidad());
        Inscripcion i = new Inscripcion(edicion, agrupacion, reglas.fianza(), fecha);
        i.setEntidad(new EntidadPresentadora("Asociación " + agrupacion.getNombre(), cif(agrupacion), true, true));
        i.setRepresentanteLegal(personaConDni());
        i.setPortavoz(personaConDni());
        i.setDireccionMusical(personaConDni());
        i.setDireccionEscenica(personaConDni());
        i.setAutoresLetra(Set.of(autores.get(contadorPersonas % autores.size())));
        i.setAutoresMusica(Set.of(autores.get((contadorPersonas + 1) % autores.size())));
        i.setDocumentacion(new DocumentacionInscripcion(true, true, true, null));
        agregarComponentes(i, agrupacion.getModalidad(), reglas);
        i.presentar(reglas);
        return inscripciones.save(i);
    }

    private void agregarComponentes(Inscripcion i, Modalidad modalidad, ReglasModalidad reglas) {
        int interpretes = switch (modalidad) {
            case CHIRIGOTA -> 9;
            case COMPARSA -> 12;
            case CORO -> 22;
            case CUARTETO -> 4;
        };
        for (int k = 0; k < interpretes; k++) {
            Instrumento instrumento = null;
            if (modalidad == Modalidad.CHIRIGOTA) {
                instrumento = k == 0 ? Instrumento.BOMBO_CON_PLATILLOS : k == 1 ? Instrumento.CAJA
                        : k == 2 ? Instrumento.GUITARRA : null;
            } else if (modalidad == Modalidad.COMPARSA && k < 3) {
                instrumento = Instrumento.GUITARRA;
            }
            CuerdaVoz cuerda = reglas.minCuerdasVoz() > 0 ? CuerdaVoz.values()[k % 4] : null;
            new Componente(personaConDni(), i, RolComponente.INTERPRETE, cuerda, instrumento);
        }
        if (modalidad == Modalidad.CORO) {
            new Componente(personaConDni(), i, RolComponente.RONDALLA, null, Instrumento.BANDURRIA);
            new Componente(personaConDni(), i, RolComponente.RONDALLA, null, Instrumento.LAUD);
            new Componente(personaConDni(), i, RolComponente.APOYO, null, null);
        }
    }

    /** Añade a la actuación las piezas que exigen las bases de la modalidad. */
    private void repertorio(Actuacion actuacion, Modalidad modalidad, List<Persona> autores) {
        for (var requisito : bases.reglas(modalidad).repertorio()) {
            TipoPieza tipo = requisito.admitidos().stream().sorted().findFirst().orElseThrow();
            for (int k = 0; k < requisito.cantidad(); k++) {
                List<String> titulos = TITULOS.get(tipo);
                PiezaMusical pieza = new PiezaMusical(titulos.get(contadorPiezas % titulos.size()), tipo,
                        autores.get(contadorPiezas % autores.size()));
                pieza.setLetra(LETRAS.get(contadorPiezas % LETRAS.size()));
                pieza.setMusica("Música original del autor");
                if (tipo == TipoPieza.CUPLE) {
                    pieza.setEstribillo("Y vuelta a empezar, que no hay quien nos pare.");
                }
                contadorPiezas++;
                actuacion.agregarPieza(piezas.save(pieza));
            }
        }
    }

    private Usuario cuenta(String username, String password, Rol rol, String email) {
        Usuario usuario = new Usuario(username, encoder.encode(password), rol);
        usuario.setEmail(new Email(email));
        return usuarios.save(usuario);
    }

    private Jurado jurado(String nombre, String apellidos, String especialidad, Usuario usuario) {
        return jurados.save(new Jurado(personas.save(new Persona(nombre, apellidos)), usuario, especialidad));
    }

    private Agrupacion agrupacion(String nombre, Modalidad modalidad, String localidad) {
        return agrupaciones.save(new Agrupacion(nombre, modalidad, localidad));
    }

    private Persona persona() {
        int n = contadorPersonas++;
        return personas.save(new Persona(NOMBRES[n % NOMBRES.length],
                APELLIDOS[(n * 7) % APELLIDOS.length] + " " + APELLIDOS[(n * 5 + 3) % APELLIDOS.length]));
    }

    private Persona personaConDni() {
        Persona persona = new Persona(NOMBRES[contadorPersonas % NOMBRES.length],
                APELLIDOS[(contadorPersonas * 7) % APELLIDOS.length] + " "
                        + APELLIDOS[(contadorPersonas * 5 + 3) % APELLIDOS.length]);
        persona.setDni(dni(30_000_000 + 1013 * contadorPersonas++));
        return personas.save(persona);
    }

    /** DNI sintético con su letra de control correcta. */
    private static String dni(int numero) {
        return String.format("%08d", numero) + "TRWAGMYFPDXBNJZSQVHLCKE".charAt(numero % 23);
    }

    /** CIF sintético de asociación (letra G) con su dígito de control correcto. */
    private static String cif(Agrupacion agrupacion) {
        String cuerpo = String.format("%07d", 1_000_000 + Math.abs(agrupacion.getNombre().hashCode()) % 8_000_000);
        int suma = 0;
        for (int k = 0; k < 7; k++) {
            int d = cuerpo.charAt(k) - '0';
            if (k % 2 == 0) {
                d *= 2;
                d = d / 10 + d % 10;
            }
            suma += d;
        }
        return "G" + cuerpo + (10 - suma % 10) % 10;
    }
}
