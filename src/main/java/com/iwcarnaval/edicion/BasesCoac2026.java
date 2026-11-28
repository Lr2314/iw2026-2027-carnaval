package com.iwcarnaval.edicion;

import com.iwcarnaval.actuacion.TipoPieza;
import com.iwcarnaval.agrupacion.Instrumento;
import com.iwcarnaval.agrupacion.Modalidad;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Bases e inscripción del concurso de 2026, categoría de adultos: <b>único lugar</b> donde viven las cifras
 * del reglamento (fianzas, límites de componentes, estructura de repertorio y tiempos). Cuando las bases
 * cambien de un año a otro, se modifica solo esta clase.
 *
 * <p>Las entidades no la conocen: los servicios se la pasan como parámetro a las comprobaciones.</p>
 */
@Component
public class BasesCoac2026 {

    /** Tiempo máximo en escena, en minutos, incluyendo montaje y actuación. */
    public static final int MAX_MINUTOS_ESCENA = 45;

    /** Antelación mínima, en días naturales, con la que debe entregarse el proyecto de escenografía. */
    public static final int DIAS_ANTELACION_PROYECTO = 30;

    private static final BigDecimal FIANZA_GENERAL = new BigDecimal("300.00");
    private static final BigDecimal FIANZA_CUARTETO = new BigDecimal("150.00");

    private static final ReglasModalidad CORO = new ReglasModalidad(FIANZA_GENERAL, 18, 35, 63, 3,
            Set.of(),
            List.of(RequisitoPieza.de(TipoPieza.PRESENTACION, 1), RequisitoPieza.de(TipoPieza.TANGO, 2),
                    RequisitoPieza.de(TipoPieza.CUPLE, 2), RequisitoPieza.de(TipoPieza.POPURRI, 1)));

    private static final ReglasModalidad CHIRIGOTA = new ReglasModalidad(FIANZA_GENERAL, 7, 12, 26, 0,
            Set.of(Instrumento.BOMBO_CON_PLATILLOS, Instrumento.CAJA),
            List.of(RequisitoPieza.de(TipoPieza.PRESENTACION, 1), RequisitoPieza.de(TipoPieza.PASODOBLE, 2),
                    RequisitoPieza.de(TipoPieza.CUPLE, 2), RequisitoPieza.de(TipoPieza.POPURRI, 1)));

    private static final ReglasModalidad COMPARSA = new ReglasModalidad(FIANZA_GENERAL, 10, 15, 30, 2,
            Set.of(),
            List.of(RequisitoPieza.de(TipoPieza.PRESENTACION, 1), RequisitoPieza.de(TipoPieza.PASODOBLE, 2),
                    RequisitoPieza.de(TipoPieza.CUPLE, 2), RequisitoPieza.de(TipoPieza.POPURRI, 1)));

    private static final ReglasModalidad CUARTETO = new ReglasModalidad(FIANZA_CUARTETO, 3, 5, 15, 0,
            Set.of(),
            List.of(RequisitoPieza.de(TipoPieza.PARODIA, 1), RequisitoPieza.de(TipoPieza.CUPLE, 2),
                    RequisitoPieza.unaDe(TipoPieza.TEMA_LIBRE, TipoPieza.POPURRI)));

    /**
     * @param modalidad modalidad de la agrupación
     * @return las condiciones que fijan las bases para esa modalidad
     */
    public ReglasModalidad reglas(Modalidad modalidad) {
        return switch (modalidad) {
            case CORO -> CORO;
            case CHIRIGOTA -> CHIRIGOTA;
            case COMPARSA -> COMPARSA;
            case CUARTETO -> CUARTETO;
        };
    }

    /**
     * @param modalidad modalidad de la agrupación
     * @return fianza de inscripción: 300 € para coros, chirigotas y comparsas y 150 € para cuartetos
     */
    public BigDecimal fianza(Modalidad modalidad) {
        return reglas(modalidad).fianza();
    }
}
