package com.iwcarnaval.agrupacion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/** Implementación simulada de {@link PasarelaPago}: da siempre por buena la operación. */
@Component
public class PasarelaPagoSimulada implements PasarelaPago {

    private static final Logger log = LoggerFactory.getLogger(PasarelaPagoSimulada.class);

    @Override
    public void cobrarFianza(UUID inscripcionId, BigDecimal importe) {
        log.info("Fianza cobrada: {} EUR de la inscripción {}", importe, inscripcionId);
    }
}
