package com.farmacia.recebimento.controller;

import com.farmacia.recebimento.dto.MercadoriaDTO.*;
import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import com.farmacia.recebimento.service.RecebimentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para o fluxo de recebimento de mercadorias.
 *
 * Endpoints principais:
 *   POST   /api/recebimento                          → registrar chegada de mercadoria
 *   POST   /api/recebimento/{id}/conferir-controlado → farmacêutico confere controlado
 *   POST   /api/recebimento/{id}/guardar-com-chave   → farmacêutico guarda com chave
 *   GET    /api/recebimento                          → listar todas
 *   GET    /api/recebimento/{id}                     → buscar por id
 *   GET    /api/recebimento/status/{status}          → filtrar por status
 *   GET    /api/recebimento/tipo/{tipo}              → filtrar por tipo
 */
@RestController
@RequestMapping("/api/recebimento")
public class RecebimentoController {

    private final RecebimentoService service;

    public RecebimentoController(RecebimentoService service) {
        this.service = service;
    }

    // ── Estoquista: registra chegada ──────────────────────────────────────────

    @PostMapping
    public ResponseEntity<MercadoriaResponse> registrarChegada(
            @Valid @RequestBody RegistrarChegadaRequest request) {
        MercadoriaResponse response = service.registrarChegada(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── Farmacêutico: confere controlado ─────────────────────────────────────

    @PostMapping("/{id}/conferir-controlado")
    public ResponseEntity<MercadoriaResponse> conferirControlado(
            @PathVariable Long id,
            @Valid @RequestBody ConferirControladoRequest request) {
        return ResponseEntity.ok(service.conferirControladoPeloFarmaceutico(id, request));
    }

    @PostMapping("/{id}/guardar-com-chave")
    public ResponseEntity<MercadoriaResponse> guardarComChave(@PathVariable Long id) {
        return ResponseEntity.ok(service.guardarComChave(id));
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<MercadoriaResponse>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MercadoriaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorIdResponse(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<MercadoriaResponse>> listarPorStatus(
            @PathVariable StatusRecebimento status) {
        return ResponseEntity.ok(service.listarPorStatus(status));
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MercadoriaResponse>> listarPorTipo(
            @PathVariable TipoProduto tipo) {
        return ResponseEntity.ok(service.listarPorTipo(tipo));
    }
}
