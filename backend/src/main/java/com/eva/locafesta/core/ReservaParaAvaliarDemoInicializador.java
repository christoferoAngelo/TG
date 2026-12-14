package com.eva.locafesta.core;

import com.eva.locafesta.espaco.Espaco;
import com.eva.locafesta.espaco.EspacoRepository;
import com.eva.locafesta.reserva.RepasseRegras;
import com.eva.locafesta.reserva.Reserva;
import com.eva.locafesta.reserva.ReservaRepository;
import com.eva.locafesta.usuario.Usuario;
import com.eva.locafesta.usuario.UsuarioRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 * Uma reserva aprovada, paga e sem nota, encerrada há 2 dias,
 * para o botão Avaliar aparecer na demonstração.
 * O prazo de avaliação é de 7 dias após o fim do evento.
 */
@Component
@Order(62)
public class ReservaParaAvaliarDemoInicializador implements ApplicationRunner {

    static final String MARCA = "[DEMO-AVALIAR]";
    static final String MARCA_PROBLEMA = "[DEMO-PROBLEMA]";
    private static final String LOCATARIO_UID = "dZ1lkQfXTZXfiio36x1Vg2s8nGi1";

    private final UsuarioRepository usuarioRepository;
    private final EspacoRepository espacoRepository;
    private final ReservaRepository reservaRepository;

    public ReservaParaAvaliarDemoInicializador(
            UsuarioRepository usuarioRepository,
            EspacoRepository espacoRepository,
            ReservaRepository reservaRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.espacoRepository = espacoRepository;
        this.reservaRepository = reservaRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Usuario locatario = usuarioRepository.findByFirebaseUid(LOCATARIO_UID).orElse(null);
        if (locatario == null) {
            System.out.println("[demo-avaliar] Locatário de demonstração não encontrado.");
            return;
        }

        LocalDate data = LocalDate.now().minusDays(2);
        Reserva aberta = reservaRepository.findByObservacaoStartingWith(MARCA).stream()
                .filter(r -> r.getNota() == null)
                .filter(r -> "APROVADA".equalsIgnoreCase(r.getStatus()))
                .max(Comparator.comparing(Reserva::getId))
                .orElse(null);

        if (aberta != null) {
            boolean noPrazo = aberta.getDataEvento() != null
                    && !aberta.getDataEvento().isBefore(LocalDate.now().minusDays(6))
                    && aberta.getDataEvento().isBefore(LocalDate.now());
            if (!noPrazo) {
                aberta.setDataEvento(data);
            }
            aberta.setHoraInicio(LocalTime.of(8, 0));
            aberta.setHoraFim(LocalTime.of(18, 0));
            aberta.setStatus("APROVADA");
            aberta.setPagamentoLiberado(true);
            aberta.setPago(true);
            aberta.setSituacaoRepasse(RepasseRegras.RETIDO);
            aberta.setRepasseLiberadoEm(null);
            reservaRepository.save(aberta);
            System.out.println("[demo-avaliar] Reserva para avaliar reposicionada em " + data + ".");
            garantirProblema(locatario, aberta.getEspaco());
            return;
        }

        Espaco espaco = escolherEspaco(locatario.getId());
        if (espaco == null) {
            System.out.println("[demo-avaliar] Nenhum espaço de outro locador.");
            garantirProblema(locatario, null);
            return;
        }

        BigDecimal valor = espaco.getValorDiaria() != null ? espaco.getValorDiaria() : new BigDecimal("950.00");
        reservaRepository.save(Reserva.builder()
                .espaco(espaco)
                .locatario(locatario)
                .dataEvento(data)
                .horaInicio(LocalTime.of(8, 0))
                .horaFim(LocalTime.of(18, 0))
                .valorTotal(valor)
                .status("APROVADA")
                .pagamentoLiberado(true)
                .pago(true)
                .situacaoRepasse(RepasseRegras.RETIDO)
                .observacao(MARCA + " apresentação · " + espaco.getTitulo())
                .build());
        System.out.println("[demo-avaliar] Reserva para avaliar criada em " + data + ".");
        garantirProblema(locatario, espaco);
    }

    private void garantirProblema(Usuario locatario, Espaco espacoPreferido) {
        LocalDate data = LocalDate.now().minusDays(4);
        Reserva problema = reservaRepository.findByObservacaoStartingWith(MARCA_PROBLEMA).stream()
                .filter(r -> "APROVADA".equalsIgnoreCase(r.getStatus()))
                .max(Comparator.comparing(Reserva::getId))
                .orElse(null);
        Espaco espaco = espacoPreferido != null ? espacoPreferido : escolherEspaco(locatario.getId());
        if (problema == null && espaco == null) return;

        if (problema == null) {
            BigDecimal valor = espaco.getValorDiaria() != null ? espaco.getValorDiaria() : new BigDecimal("950.00");
            reservaRepository.save(Reserva.builder()
                    .espaco(espaco)
                    .locatario(locatario)
                    .dataEvento(data)
                    .horaInicio(LocalTime.of(8, 0))
                    .horaFim(LocalTime.of(18, 0))
                    .valorTotal(valor)
                    .status("APROVADA")
                    .pagamentoLiberado(true)
                    .pago(true)
                    .situacaoRepasse(RepasseRegras.RETIDO)
                    .observacao(MARCA_PROBLEMA + " apresentação · " + espaco.getTitulo())
                    .build());
            System.out.println("[demo-avaliar] Reserva com problema criada em " + data + ".");
            return;
        }

        problema.setDataEvento(data);
        problema.setHoraInicio(LocalTime.of(8, 0));
        problema.setHoraFim(LocalTime.of(18, 0));
        problema.setStatus("APROVADA");
        problema.setPagamentoLiberado(true);
        problema.setPago(true);
        problema.setSituacaoRepasse(RepasseRegras.RETIDO);
        problema.setRepasseLiberadoEm(null);
        problema.setRelatoProblema(null);
        problema.setRelatoEm(null);
        reservaRepository.save(problema);
    }

    private Espaco escolherEspaco(Long locatarioId) {
        List<Espaco> espacos = espacoRepository.findAll();
        return espacos.stream()
                .filter(e -> e.getLocador() == null
                        || e.getLocador().getUsuario() == null
                        || !locatarioId.equals(e.getLocador().getUsuario().getId()))
                .filter(e -> e.getTitulo() != null && e.getTitulo().contains("Acácias"))
                .findFirst()
                .orElseGet(() -> espacos.stream()
                        .filter(e -> e.getLocador() == null
                                || e.getLocador().getUsuario() == null
                                || !locatarioId.equals(e.getLocador().getUsuario().getId()))
                        .findFirst()
                        .orElse(null));
    }
}
