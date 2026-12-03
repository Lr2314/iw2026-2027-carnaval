package com.iwcarnaval.agrupacion;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Colaborador externo: pasarela de pago de la fianza (ver diagrama de contexto C4).
 *
 * <p>Interfaz con una implementación simulada: sustituirla por una real no obliga a tocar el negocio.</p>
 */
public interface PasarelaPago {

    /**
     * Cobra la fianza de una inscripción.
     *
     * @param inscripcionId inscripción que se paga
     * @param importe       importe en euros
     */
    void cobrarFianza(UUID inscripcionId, BigDecimal importe);
}
