package com.farmacia.recebimento.dto;

import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

// ── Request: registrar chegada de mercadoria ──────────────────────────────────
public class MercadoriaDTO {

    public record RegistrarChegadaRequest(
            @NotBlank(message = "Nome do produto é obrigatório")
            String nomeProduto,

            @NotBlank(message = "Número do lote é obrigatório")
            String numeroLote,

            @NotNull(message = "Data de validade é obrigatória")
            @Future(message = "Data de validade deve ser futura")
            LocalDate dataValidade,

            @NotBlank(message = "Número da nota fiscal é obrigatório")
            String numeroNotaFiscal,

            @NotNull(message = "Tipo de produto é obrigatório")
            TipoProduto tipoProduto
    ) {}

    // ── Request: farmacêutico confere controlado ──────────────────────────────
    public record ConferirControladoRequest(
            @NotBlank(message = "Observações do farmacêutico são obrigatórias")
            String observacoesFarmaceutico
    ) {}

    // ── Response genérica ─────────────────────────────────────────────────────
    public record MercadoriaResponse(
            Long id,
            String nomeProduto,
            String numeroLote,
            LocalDate dataValidade,
            String numeroNotaFiscal,
            TipoProduto tipoProduto,
            StatusRecebimento status,
            String localizacaoArmazenagem,
            String observacoesFarmaceutico,
            LocalDateTime criadoEm,
            LocalDateTime atualizadoEm
    ) {}
}
