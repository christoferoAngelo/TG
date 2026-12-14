package com.eva.locafesta.reserva;

import com.eva.locafesta.espaco.Espaco;
import com.eva.locafesta.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity 
@Table(name = "reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "espaco_id", nullable = false)
    @JsonIgnoreProperties("reservas")
    private Espaco espaco;

    @ManyToOne
    @JoinColumn(name = "locatario_id", nullable = false)
    private Usuario locatario;

    private LocalDate dataEvento;

    @CreationTimestamp
    @Column(name = "criado_em", updatable = false)
    private LocalDateTime criadoEm;

    // Intervalo efetivamente reservado no dia. Nulos = reservas antigas
    // (anteriores ao controle por horário), tratadas como dia inteiro.
    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "hora_fim")
    private LocalTime horaFim;

    private BigDecimal valorTotal;
    // Status: PENDENTE, APROVADA, REJEITADA, CANCELADA
    @Builder.Default
    private String status = "PENDENTE"; 

    @Column(length = 500) // Opcional: aumenta o limite de caracteres no banco
    private String observacao;

    // --- Avaliação (preenchidos só depois que o evento acontece) ---
    private Integer nota; // 1 a 5

    @Column(length = 500)
    private String comentarioAvaliacao;

    private LocalDateTime dataAvaliacao;

    // LOCATARIO ou LOCADOR. Preenchido só depois do cancelamento.
    @Column(name = "cancelado_por", length = 20)
    private String canceladoPor;

    // TOTAL, PARCIAL, SEM_REEMBOLSO ou SEM_COBRANCA (informativo; sem estorno real).
    @Column(name = "condicao_reembolso", length = 40)
    private String condicaoReembolso;

    @Column(name = "cancelado_em")
    private LocalDateTime canceladoEm;

    @Builder.Default
    @Column(name = "pagamento_liberado", nullable = false)
    private boolean pagamentoLiberado = false;

    /** True depois que o locatário conclui o pagamento (ex.: Mercado Pago). */
    @Builder.Default
    @Column(name = "pago", nullable = false)
    private boolean pago = false;

    /** Dia em que o pagamento foi confirmado. O valor segue retido até o repasse. */
    @Column(name = "pago_em")
    private LocalDate pagoEm;

    /** RETIDO, LIBERADO, SUSPENSO ou REEMBOLSADO. Nulo enquanto não houver pagamento. */
    @Column(name = "situacao_repasse", length = 20)
    private String situacaoRepasse;

    /** Dia em que o valor passou a contar como faturamento do locador. */
    @Column(name = "repasse_liberado_em")
    private LocalDate repasseLiberadoEm;

    @Column(name = "relato_problema", length = 500)
    private String relatoProblema;

    @Column(name = "relato_em")
    private LocalDateTime relatoEm;

}
