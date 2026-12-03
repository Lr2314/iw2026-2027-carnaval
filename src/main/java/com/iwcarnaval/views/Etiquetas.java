package com.iwcarnaval.views;

import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.agrupacion.CuerdaVoz;
import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.RolComponente;
import com.iwcarnaval.agrupacion.EstadoInscripcion;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.common.Nota;
import com.iwcarnaval.edicion.Fase;
import com.iwcarnaval.usuario.Rol;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Textos para el usuario. Las enumeraciones del dominio ({@code PADEL}) se traducen aquí a
 * etiquetas legibles ({@code «Pádel»}): el formato y los textos son de la presentación, no del
 * negocio: la regla seguiría siendo cierta en una hoja de papel, el texto no.
 *
 * <p>Usa <b>expresiones {@code switch}</b> de Java moderno: devuelven un valor y el
 * compilador comprueba que se cubren todos los casos.</p>
 */
public final class Etiquetas {

    private static final Locale ES = Locale.of("es", "ES");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", ES);

    private Etiquetas() {
    }

    public static String modalidad(Modalidad m) {
        return m == null ? "" : switch (m) {
            case COMPARSA -> "Comparsa";
            case CHIRIGOTA -> "Chirigota";
            case CORO -> "Coro";
            case CUARTETO -> "Cuarteto";
        };
    }

    public static String fase(Fase f) {
        return f == null ? "" : switch (f) {
            case PRELIMINAR -> "Preliminar";
            case CUARTOS -> "Cuartos de final";
            case SEMIFINAL -> "Semifinal";
            case FINAL -> "Final";
        };
    }

    public static String estado(EstadoInscripcion e) {
        return e == null ? "" : switch (e) {
            case BORRADOR -> "Borrador";
            case INSCRITA -> "Inscrita";
            case SUBSANACION_PENDIENTE -> "Subsanación pendiente";
            case BAJA_COMUNICADA -> "Baja comunicada";
        };
    }

    public static String tipoPieza(TipoPieza t) {
        return t == null ? "" : switch (t) {
            case PRESENTACION -> "Presentación";
            case PASODOBLE -> "Pasodoble";
            case TANGO -> "Tango";
            case CUPLE -> "Cuplé";
            case POPURRI -> "Popurrí";
            case PARODIA -> "Parodia";
            case TEMA_LIBRE -> "Tema libre";
        };
    }

    public static String rol(Rol r) {
        return r == null ? "" : switch (r) {
            case MUNICIPAL -> "Administrador";
            case JURADO -> "Jurado";
            case AGRUPACION -> "Agrupación";
        };
    }

    public static String modalidadPlural(Modalidad m) {
        return m == null ? "" : switch (m) {
            case COMPARSA -> "Comparsas";
            case CHIRIGOTA -> "Chirigotas";
            case CORO -> "Coros";
            case CUARTETO -> "Cuartetos";
        };
    }

    /** @return identificador de la modalidad para direcciones web y clases de estilo */
    public static String slug(Modalidad m) {
        return m.name().toLowerCase();
    }

    public static String rolComponente(RolComponente r) {
        return r == null ? "" : switch (r) {
            case INTERPRETE -> "Componente";
            case RONDALLA -> "Rondalla";
            case APOYO -> "Apoyo en el teatro";
        };
    }

    public static String cuerda(CuerdaVoz c) {
        return c == null ? "" : switch (c) {
            case PRIMERA -> "Primera";
            case SEGUNDA -> "Segunda";
            case TERCERA -> "Tercera";
            case CUARTA -> "Cuarta";
        };
    }

    public static String instrumento(Instrumento i) {
        return i == null ? "" : switch (i) {
            case BOMBO_CON_PLATILLOS -> "Bombo con platillos";
            case CAJA -> "Caja";
            case GUITARRA -> "Guitarra";
            case BANDURRIA -> "Bandurria";
            case LAUD -> "Laúd";
            case OTRO -> "Otro";
        };
    }

    /** @return fecha corta, p. ej. «8 de enero» */
    public static String fechaCorta(LocalDate fecha) {
        return fecha == null ? "" : DateTimeFormatter.ofPattern("d 'de' MMMM", ES).format(fecha);
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public static String nota(Nota nota) {
        return nota == null ? "—" : String.format(ES, "%.2f", nota.valor());
    }

    public static String euros(BigDecimal importe) {
        return importe == null ? "" : String.format(ES, "%.2f €", importe);
    }

    public static String si(boolean valor) {
        return valor ? "Sí" : "No";
    }
}
