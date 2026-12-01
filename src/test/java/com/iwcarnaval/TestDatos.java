package com.iwcarnaval;

import com.iwcarnaval.agrupacion.Agrupacion;
import com.iwcarnaval.agrupacion.Componente;
import com.iwcarnaval.agrupacion.CuerdaVoz;
import com.iwcarnaval.agrupacion.DocumentacionInscripcion;
import com.iwcarnaval.agrupacion.EntidadPresentadora;
import com.iwcarnaval.agrupacion.Inscripcion;
import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.Modalidad;
import com.iwcarnaval.agrupacion.Persona;
import com.iwcarnaval.agrupacion.RolComponente;
import com.iwcarnaval.edicion.BasesCoac2026;
import com.iwcarnaval.edicion.Edicion;
import com.iwcarnaval.edicion.PlazoInscripcion;

import java.time.LocalDate;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Datos de prueba válidos: DNI con su letra de control, ediciones e inscripciones que cumplen las bases. */
public final class TestDatos {

    public static final LocalDate HOY = LocalDate.of(2027, 1, 15);
    public static final BasesCoac2026 BASES = new BasesCoac2026();
    private static int contador = 0;

    private TestDatos() {
    }

    /** DNI sintético con su letra de control correcta. */
    public static String dni(int numero) {
        return String.format("%08d", 20_000_000 + numero) + "TRWAGMYFPDXBNJZSQVHLCKE".charAt((20_000_000 + numero) % 23);
    }

    public static Edicion edicion() {
        return new Edicion(2027, "Bases", new PlazoInscripcion(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 31)));
    }

    public static Agrupacion agrupacion(String nombre, Modalidad modalidad) {
        return new Agrupacion(nombre, modalidad, "Cádiz");
    }

    /** Persona con DNI válido y único. */
    public static Persona persona() {
        Persona p = new Persona("Nombre" + contador, "Apellido" + contador);
        p.setDni(dni(contador++));
        return p;
    }

    /** Inscripción en borrador con todos los datos pero sin presentar. */
    public static Inscripcion completaSinPresentar(Edicion edicion, Agrupacion agrupacion, UnaryOperator<Persona> guardar) {
        var reglas = BASES.reglas(agrupacion.getModalidad());
        Inscripcion i = new Inscripcion(edicion, agrupacion, reglas.fianza(), HOY);
        i.setEntidad(new EntidadPresentadora("Asociación Cultural", "A58818501", true, true));
        i.setRepresentanteLegal(guardar.apply(persona()));
        i.setPortavoz(guardar.apply(persona()));
        i.setDireccionMusical(guardar.apply(persona()));
        i.setDireccionEscenica(guardar.apply(persona()));
        i.setAutoresLetra(Set.of(guardar.apply(persona())));
        i.setAutoresMusica(Set.of(guardar.apply(persona())));
        i.setDocumentacion(new DocumentacionInscripcion(true, true, true, null));
        for (int k = 0; k < reglas.minComponentes(); k++) {
            Instrumento instrumento = agrupacion.getModalidad() == Modalidad.CHIRIGOTA
                    ? (k == 0 ? Instrumento.BOMBO_CON_PLATILLOS : k == 1 ? Instrumento.CAJA : null) : null;
            CuerdaVoz cuerda = reglas.minCuerdasVoz() > 0 ? CuerdaVoz.values()[k % 4] : null;
            new Componente(guardar.apply(persona()), i, RolComponente.INTERPRETE, cuerda, instrumento);
        }
        return i;
    }

    /** Inscripción presentada (estado INSCRITA) que cumple todas las bases de su modalidad. */
    public static Inscripcion completa(Edicion edicion, Agrupacion agrupacion) {
        return completa(edicion, agrupacion, p -> p);
    }

    public static Inscripcion completa(Edicion edicion, Agrupacion agrupacion, UnaryOperator<Persona> guardar) {
        Inscripcion i = completaSinPresentar(edicion, agrupacion, guardar);
        i.presentar(BASES.reglas(agrupacion.getModalidad()));
        return i;
    }
}
