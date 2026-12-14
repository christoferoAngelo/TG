export const DIAS_REEMBOLSO_TOTAL = 15;
export const DIAS_REEMBOLSO_PARCIAL = 7;
export const PERCENTUAL_REEMBOLSO_PARCIAL = 50;
/** Termos, item 6.1: relato e avaliação ficam abertos por 7 dias após o fim do evento. */
export const DIAS_RELATO_RESERVA = 7;

export function textoReembolsoDoAnuncio() {
    return `Neste anúncio, uma reserva confirmada tem reembolso total se o cancelamento ocorrer com ${DIAS_REEMBOLSO_TOTAL} dias ou mais de antecedência, reembolso parcial de ${PERCENTUAL_REEMBOLSO_PARCIAL}% se ocorrer entre ${DIAS_REEMBOLSO_PARCIAL} e ${DIAS_REEMBOLSO_TOTAL - 1} dias antes, e não há reembolso se o cancelamento for feito com menos de ${DIAS_REEMBOLSO_PARCIAL} dias de antecedência.`;
}

function hhmm(hora) {
    if (!hora) return "";
    if (Array.isArray(hora)) {
        return `${String(hora[0]).padStart(2, "0")}:${String(hora[1] ?? 0).padStart(2, "0")}`;
    }
    return String(hora).slice(0, 5);
}

function instanteEvento(reserva, hora, padrao) {
    const iso = String(reserva?.dataEvento || "");
    if (!iso) return null;
    const [ano, mes, dia] = iso.split("-").map(Number);
    if (!ano || !mes || !dia) return null;
    const texto = hhmm(hora) || padrao;
    const [h, m] = texto.split(":").map(Number);
    return new Date(ano, mes - 1, dia, h || 0, m || 0, 0, 0);
}

export function inicioEvento(reserva) {
    return instanteEvento(reserva, reserva?.horaInicio, "00:00") || new Date(NaN);
}

export function fimEvento(reserva) {
    return instanteEvento(reserva, reserva?.horaFim, "00:00");
}

export function eventoEncerrado(reserva) {
    const fim = fimEvento(reserva);
    return fim != null && fim <= new Date();
}

export function limiteAvaliacao(reserva) {
    const fim = fimEvento(reserva);
    if (!fim) return null;
    return new Date(fim.getTime() + DIAS_RELATO_RESERVA * 86400000);
}

export function dentroDoPrazoAvaliacao(reserva) {
    const limite = limiteAvaliacao(reserva);
    return limite != null && new Date() <= limite;
}

export function podeAvaliarReserva(reserva) {
    return (reserva?.status || "").toUpperCase() === "APROVADA"
        && reserva?.situacaoRepasse === "LIBERADO"
        && (reserva?.nota == null || reserva?.nota === "")
        && eventoEncerrado(reserva)
        && dentroDoPrazoAvaliacao(reserva);
}

/** Textos da reserva confirmada depois que o horário de início passa. O status no banco continua APROVADA. */
export function situacaoEvento(reserva) {
    if ((reserva?.status || "").toUpperCase() !== "APROVADA" || !reserva?.dataEvento) return "";
    const inicio = inicioEvento(reserva);
    const fim = fimEvento(reserva);
    if (!fim || Number.isNaN(inicio.getTime())) return "";
    const agora = new Date();
    if (agora < inicio) return "";
    if (agora < fim) return "O evento já começou.";
    if (reserva.nota != null && reserva.nota !== "") return "Evento finalizado e com avaliação enviada.";
    if (reserva.situacaoRepasse === "LIBERADO" && dentroDoPrazoAvaliacao(reserva)) {
        return "Evento finalizado, com pendência de avaliação.";
    }
    if (dentroDoPrazoAvaliacao(reserva)) return "Evento finalizado.";
    return "Evento finalizado sem avaliação.";
}

export function diasAteEvento(reserva) {
    const inicio = inicioEvento(reserva);
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);
    const diaEvento = new Date(inicio);
    diaEvento.setHours(0, 0, 0, 0);
    return Math.round((diaEvento - hoje) / 86400000);
}

export function condicaoReembolso(reserva) {
    if ((reserva?.status || "").toUpperCase() !== "APROVADA") return "SEM_COBRANCA";
    const dias = diasAteEvento(reserva);
    if (dias >= DIAS_REEMBOLSO_TOTAL) return "TOTAL";
    if (dias >= DIAS_REEMBOLSO_PARCIAL) return "PARCIAL";
    return "SEM_REEMBOLSO";
}

export function mensagemReembolso(condicao) {
    if (condicao === "TOTAL") return "Será feito reembolso total.";
    if (condicao === "PARCIAL") return `Será feito reembolso parcial de ${PERCENTUAL_REEMBOLSO_PARCIAL}%.`;
    if (condicao === "SEM_REEMBOLSO") return "Sem reembolso.";
    return "Pedido ainda não confirmado, sem cobrança.";
}

export function podeCancelarLocatario(reserva) {
    const status = (reserva?.status || "").toUpperCase();
    if (status !== "PENDENTE" && status !== "APROVADA") return false;
    if (!reserva?.dataEvento) return false;
    return new Date() < inicioEvento(reserva);
}

export function rotuloRepasse(reserva) {
    const situacao = reserva?.situacaoRepasse;
    if (situacao === "LIBERADO") return "Repasse liberado";
    if (situacao === "SUSPENSO") return "Repasse suspenso";
    if (situacao === "REEMBOLSADO") return "Reembolso registrado";
    if (reserva?.pago && (situacao === "RETIDO" || !situacao)) return "Pago · retido";
    if ((reserva?.status || "").toUpperCase() === "APROVADA" && reserva?.pagamentoLiberado && !reserva?.pago) {
        return "Aguardando pagamento";
    }
    return "";
}

export function podeTratarRepasse(reserva) {
    if ((reserva?.status || "").toUpperCase() !== "APROVADA" || !reserva?.pago) return false;
    if ((reserva?.situacaoRepasse || "RETIDO") !== "RETIDO") return false;
    return eventoEncerrado(reserva) && dentroDoPrazoAvaliacao(reserva);
}

export function podeCancelarLocador(reserva) {
    if ((reserva?.status || "").toUpperCase() !== "APROVADA") return false;
    if (!reserva?.dataEvento) return false;
    return new Date() < inicioEvento(reserva);
}

export function avisoPrazoLocador(reserva) {
    return situacaoEvento(reserva);
}

export function textoCancelamento(reserva) {
    if ((reserva?.status || "").toUpperCase() !== "CANCELADA") return "";
    const quem = reserva.canceladoPor === "LOCADOR"
        ? "Cancelada pelo locador."
        : reserva.canceladoPor === "LOCATARIO"
            ? "Cancelada pelo locatário."
            : "Cancelada.";
    const condicao = reserva.condicaoReembolso === "TOTAL"
        ? "Será feito reembolso total."
        : reserva.condicaoReembolso === "PARCIAL"
            ? "Será feito reembolso parcial de 50%."
            : reserva.condicaoReembolso === "SEM_REEMBOLSO"
                ? "Sem reembolso."
                : reserva.condicaoReembolso === "SEM_COBRANCA"
                    ? "Pedido ainda não confirmado, sem cobrança."
                    : "";
    return [quem, condicao, "A data voltou a ficar disponível."].filter(Boolean).join(" ");
}
