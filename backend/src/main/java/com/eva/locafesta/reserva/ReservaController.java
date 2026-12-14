package com.eva.locafesta.reserva;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Devolve a mensagem de erro (400/404/409...) no corpo da resposta, como o EspacoController faz
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> tratarErroDeNegocio(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
    }

    @PostMapping
    public ResponseEntity<ReservaResponseDTO> solicitarReserva(
            @RequestBody ReservaDTO dto, 
            @RequestHeader("Usuario-Id") Long usuarioId) {
        
        return ResponseEntity.ok(reservaService.criarReserva(dto, usuarioId));
    }

    // Rota pública: períodos e horários livres/ocupados de um espaço numa data
    // GET /api/reservas/espaco/{espacoId}/disponibilidade?data=2026-11-20
    @GetMapping("/espaco/{espacoId}/datas-sem-vaga")
    public ResponseEntity<List<LocalDate>> datasSemVaga(
            @PathVariable Long espacoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate de,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ate) {
        return ResponseEntity.ok(reservaService.datasSemVaga(espacoId, de, ate));
    }

    @GetMapping("/espaco/{espacoId}/disponibilidade")
    public ResponseEntity<DisponibilidadeDTO> disponibilidade(
            @PathVariable Long espacoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(reservaService.consultarDisponibilidade(espacoId, data));
    }

    // Rota para listar solicitações recebidas pelo locador (filtro opcional por status)
    @GetMapping("/minhas-solicitacoes")
    public ResponseEntity<List<ReservaResponseDTO>> listarMinhasSolicitacoes(
            @RequestHeader("Usuario-Id") Long usuarioId,
            @RequestParam(required = false) String status
    ) {
        List<ReservaResponseDTO> solicitacoes = reservaService.listarSolicitacoesDoLocador(usuarioId, status);
        return ResponseEntity.ok(solicitacoes);
    }

    // Rota para o locatário ver as próprias reservas
    @GetMapping("/minhas-reservas")
    public ResponseEntity<List<ReservaResponseDTO>> listarMinhasReservas(@RequestHeader("Usuario-Id") Long usuarioId) {
        List<ReservaResponseDTO> reservas = reservaService.listarMinhasReservas(usuarioId);
        return ResponseEntity.ok(reservas);
    }

    // Rota pública: avaliações de um espaço, pra exibir na página de detalhes
    @GetMapping("/espaco/{espacoId}/avaliacoes")
    public ResponseEntity<List<AvaliacaoResponseDTO>> listarAvaliacoesDoEspaco(@PathVariable Long espacoId) {
        List<AvaliacaoResponseDTO> avaliacoes = reservaService.listarAvaliacoesDoEspaco(espacoId);
        return ResponseEntity.ok(avaliacoes);
    }

    // Rota para APROVAR
    @PatchMapping("/{reservaId}/aprovar")
    public ResponseEntity<ReservaResponseDTO> aprovar(@PathVariable Long reservaId, @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.aprovarReserva(reservaId, usuarioId));
    }

    // Rota para REJEITAR
    @PatchMapping("/{reservaId}/rejeitar")
    public ResponseEntity<ReservaResponseDTO> rejeitar(@PathVariable Long reservaId, @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.rejeitarReserva(reservaId, usuarioId));
    }

    // Prévia da condição de reembolso se o locatário cancelar agora (somente leitura)
    @GetMapping("/{reservaId}/previsao-cancelamento")
    public ResponseEntity<PrevisaoCancelamentoDTO> previsaoCancelamento(
            @PathVariable Long reservaId,
            @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.preverCancelamentoLocatario(reservaId, usuarioId));
    }

    // Rota para o locatário CANCELAR um pedido que ainda não começou
    @PatchMapping("/{reservaId}/cancelar")
    public ResponseEntity<ReservaResponseDTO> cancelar(@PathVariable Long reservaId, @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.cancelarReserva(reservaId, usuarioId));
    }

    @PatchMapping("/{reservaId}/cancelar-locador")
    public ResponseEntity<ReservaResponseDTO> cancelarPeloLocador(
            @PathVariable Long reservaId,
            @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.cancelarPeloLocador(reservaId, usuarioId));
    }

    @GetMapping("/indisponiveis")
    public ResponseEntity<List<Long>> indisponiveis(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(reservaService.espacosSemVaga(data));
    }

    // Rota para o locatário AVALIAR uma reserva já concluída
    @PatchMapping("/{reservaId}/avaliar")
    public ResponseEntity<ReservaResponseDTO> avaliar(
            @PathVariable Long reservaId,
            @RequestBody AvaliacaoDTO dto,
            @RequestHeader("Usuario-Id") Long usuarioId) {

        return ResponseEntity.ok(reservaService.avaliarReserva(reservaId, usuarioId, dto));
    }

    @PatchMapping("/{reservaId}/confirmar-repasse")
    public ResponseEntity<ReservaResponseDTO> confirmarRepasse(
            @PathVariable Long reservaId,
            @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.confirmarRepasse(reservaId, usuarioId));
    }

    @PatchMapping("/{reservaId}/relatar-problema")
    public ResponseEntity<ReservaResponseDTO> relatarProblema(
            @PathVariable Long reservaId,
            @RequestBody java.util.Map<String, String> corpo,
            @RequestHeader("Usuario-Id") Long usuarioId) {
        return ResponseEntity.ok(reservaService.relatarProblema(reservaId, usuarioId, corpo.get("relato")));
    }
}
