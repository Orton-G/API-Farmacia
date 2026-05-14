package com.farmacia.recebimento.model;

import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidade que representa uma mercadoria recebida na farmácia.
 * Mapeia o fluxo completo do diagrama BPMN.
 */
@Entity
@Table(name = "mercadorias")
public class Mercadoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String nomeProduto;

    @NotBlank
    @Column(nullable = false)
    private String numeroLote;

    @NotNull
    @Column(nullable = false)
    private LocalDate dataValidade;

    @NotBlank
    @Column(nullable = false)
    private String numeroNotaFiscal;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoProduto tipoProduto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusRecebimento status = StatusRecebimento.MERCADORIA_CHEGOU;

    /** Localização física onde o produto foi guardado */
    private String localizacaoArmazenagem;

    /** Preenchido pelo farmacêutico para controlados */
    private String observacoesFarmaceutico;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    private LocalDateTime atualizadoEm;

    @PreUpdate
    public void preUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public Long getId() { return id; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getNumeroLote() { return numeroLote; }
    public void setNumeroLote(String numeroLote) { this.numeroLote = numeroLote; }

    public LocalDate getDataValidade() { return dataValidade; }
    public void setDataValidade(LocalDate dataValidade) { this.dataValidade = dataValidade; }

    public String getNumeroNotaFiscal() { return numeroNotaFiscal; }
    public void setNumeroNotaFiscal(String numeroNotaFiscal) { this.numeroNotaFiscal = numeroNotaFiscal; }

    public TipoProduto getTipoProduto() { return tipoProduto; }
    public void setTipoProduto(TipoProduto tipoProduto) { this.tipoProduto = tipoProduto; }

    public StatusRecebimento getStatus() { return status; }
    public void setStatus(StatusRecebimento status) { this.status = status; }

    public String getLocalizacaoArmazenagem() { return localizacaoArmazenagem; }
    public void setLocalizacaoArmazenagem(String localizacaoArmazenagem) { this.localizacaoArmazenagem = localizacaoArmazenagem; }

    public String getObservacoesFarmaceutico() { return observacoesFarmaceutico; }
    public void setObservacoesFarmaceutico(String observacoesFarmaceutico) { this.observacoesFarmaceutico = observacoesFarmaceutico; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
