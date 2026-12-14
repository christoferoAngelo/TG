package com.eva.locafesta.reserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RepasseSuspensoDTO(
        Long reservaId,
        String espaco,
        String locatario,
        String locador,
        LocalDate dataEvento,
        BigDecimal valorTotal,
        String relato,
        LocalDateTime relatoEm,
        String situacaoRepasse
) {
}
