package com.eva.locafesta.core;

import com.eva.locafesta.espaco.Espaco;
import com.eva.locafesta.espaco.EspacoRepository;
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
import java.util.List;

/**
 * Reservas aprovadas no futuro para o calendário da demonstração.
 * Idempotente: marca com [DEMO-FUTURO] e só completa espaços com menos de 3 datas à frente.
 */
@Component
@Order(60)
public class ReservasFuturasDemoInicializador implements ApplicationRunner {

    private static final String MARCA = "[DEMO-FUTURO]";
    private static final int[] DIAS_A_FRENTE = {8, 15, 22, 29};
    private static final List<String> EMAILS = List.of(
            "jeehbeatrizaraujo@gmail.com",
            "xongx26@gmail.com",
            "presencify@gmail.com",
            "christoferoangelo@gmail.com",
            "telaskoavara903@gmail.com"
    );

    private final UsuarioRepository usuarioRepository;
    private final EspacoRepository espacoRepository;
    private final ReservaRepository reservaRepository;

    public ReservasFuturasDemoInicializador(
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
        List<Usuario> locatarios = EMAILS.stream()
                .map(usuarioRepository::findByEmail)
                .flatMap(java.util.Optional::stream)
                .toList();
        if (locatarios.isEmpty()) {
            System.out.println("[demo-futuro] Nenhum locatário de teste; seed ignorado.");
            return;
        }

        List<Espaco> espacos = espacoRepository.findAll();
        if (espacos.isEmpty()) {
            return;
        }

        LocalDate amanha = LocalDate.now().plusDays(1);
        int criadas = 0;
        for (Espaco espaco : espacos) {
            List<Reserva> marcadas = reservaRepository.findByObservacaoStartingWith(MARCA).stream()
                    .filter(r -> r.getEspaco() != null && espaco.getId().equals(r.getEspaco().getId()))
                    .filter(r -> r.getDataEvento() != null && !r.getDataEvento().isBefore(amanha))
                    .filter(r -> "APROVADA".equalsIgnoreCase(r.getStatus()) || "PENDENTE".equalsIgnoreCase(r.getStatus()))
                    .toList();
            int faltam = 3 - marcadas.size();
            if (faltam <= 0) {
                continue;
            }
            Usuario locatario = locatarioQueNaoEhDono(espaco, locatarios);
            if (locatario == null) {
                continue;
            }
            for (int dias : DIAS_A_FRENTE) {
                if (faltam <= 0) break;
                LocalDate data = LocalDate.now().plusDays(dias);
                boolean jaMarcada = marcadas.stream().anyMatch(r -> data.equals(r.getDataEvento()));
                boolean jaOcupada = !reservaRepository
                        .findByEspacoIdAndDataEventoAndStatusIn(espaco.getId(), data, List.of("PENDENTE", "APROVADA"))
                        .isEmpty();
                if (jaMarcada || jaOcupada) {
                    continue;
                }
                reservaRepository.save(reservaDiaInteiro(espaco, locatario, data, dias, ++criadas));
                faltam--;
            }
        }
        System.out.println("[demo-futuro] " + criadas + " reservas futuras de demonstração criadas.");
    }

    private Usuario locatarioQueNaoEhDono(Espaco espaco, List<Usuario> locatarios) {
        Long donoId = espaco.getLocador() != null && espaco.getLocador().getUsuario() != null
                ? espaco.getLocador().getUsuario().getId()
                : null;
        return locatarios.stream()
                .filter(u -> donoId == null || !donoId.equals(u.getId()))
                .findFirst()
                .orElse(null);
    }

    private Reserva reservaDiaInteiro(Espaco espaco, Usuario locatario, LocalDate data, int dias, int seq) {
        BigDecimal valor = espaco.getValorDiaria() != null ? espaco.getValorDiaria() : new BigDecimal("1000.00");
        return Reserva.builder()
                .espaco(espaco)
                .locatario(locatario)
                .dataEvento(data)
                .horaInicio(espaco.getHorarioAbertura() != null ? espaco.getHorarioAbertura() : LocalTime.of(8, 0))
                .horaFim(espaco.getHorarioFechamento() != null ? espaco.getHorarioFechamento() : LocalTime.of(23, 0))
                .valorTotal(valor)
                .status("APROVADA")
                .pagamentoLiberado(true)
                .pago(false)
                .observacao(MARCA + " #" + seq + " · " + espaco.getTitulo())
                .build();
    }
}
