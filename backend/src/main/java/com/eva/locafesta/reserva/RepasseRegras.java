package com.eva.locafesta.reserva;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Retenção do pagamento até depois do evento.
 * O repasse libera quando o locatário confirma, quando passam 7 dias sem relato,
 * ou quando o suporte decide. O silêncio no fim do prazo também libera.
 */
public final class RepasseRegras {

    public static final String RETIDO = "RETIDO";
    public static final String LIBERADO = "LIBERADO";
    public static final String SUSPENSO = "SUSPENSO";
    public static final String REEMBOLSADO = "REEMBOLSADO";
    public static final int DIAS_CARENCIA = 7;

    private RepasseRegras() {
    }

    public static LocalDateTime fimEvento(Reserva reserva) {
        if (reserva.getDataEvento() == null) return null;
        LocalTime hora = reserva.getHoraFim() != null ? reserva.getHoraFim() : LocalTime.MIN;
        return LocalDateTime.of(reserva.getDataEvento(), hora);
    }

    public static LocalDateTime limiteRelato(Reserva reserva) {
        LocalDateTime fim = fimEvento(reserva);
        return fim == null ? null : fim.plusDays(DIAS_CARENCIA);
    }

    /**
     * Marca como retido o pagamento ainda sem situação e libera o que já passou
     * dos 7 dias sem relato. Não mexe em suspenso, reembolsado ou já liberado.
     *
     * @return true se a reserva foi alterada e precisa ser salva
     */
    public static boolean sincronizar(Reserva reserva) {
        if (!reserva.isPago() || !"APROVADA".equalsIgnoreCase(reserva.getStatus())) {
            return false;
        }
        boolean mudou = false;
        String situacao = reserva.getSituacaoRepasse();
        if (situacao == null || situacao.isBlank()) {
            reserva.setSituacaoRepasse(RETIDO);
            situacao = RETIDO;
            mudou = true;
        }
        if (!RETIDO.equals(situacao)) {
            return mudou;
        }
        LocalDateTime limite = limiteRelato(reserva);
        LocalDateTime agora = LocalDateTime.now(PoliticaReembolso.FUSO_BRASIL);
        if (limite != null && !agora.isBefore(limite)) {
            reserva.setSituacaoRepasse(LIBERADO);
            reserva.setRepasseLiberadoEm(limite.toLocalDate());
            return true;
        }
        return mudou;
    }

    public static void exigirJanelaDeRepasse(Reserva reserva) {
        if (!reserva.isPago() || !"APROVADA".equalsIgnoreCase(reserva.getStatus())) {
            throw new IllegalStateException("Só uma reserva paga e confirmada entra no repasse.");
        }
        LocalDateTime fim = fimEvento(reserva);
        LocalDateTime agora = LocalDateTime.now(PoliticaReembolso.FUSO_BRASIL);
        if (fim == null || fim.isAfter(agora)) {
            throw new IllegalStateException("O repasse só pode ser tratado depois que o evento termina.");
        }
        LocalDateTime limite = limiteRelato(reserva);
        if (limite != null && !agora.isBefore(limite)) {
            throw new IllegalStateException("O prazo de 7 dias após o evento já encerrou.");
        }
        if (!RETIDO.equals(reserva.getSituacaoRepasse())) {
            throw new IllegalStateException("Este repasse já foi confirmado, suspenso ou encerrado.");
        }
    }
}
