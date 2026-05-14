package com.farmacia.recebimento.service;

import com.farmacia.recebimento.dto.MercadoriaDTO.*;
import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import com.farmacia.recebimento.model.Mercadoria;
import com.farmacia.recebimento.repository.MercadoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço principal que implementa o fluxo de recebimento de mercadorias
 * conforme o diagrama BPMN:
 *
 *  1. Mercadoria chega → nota fiscal registrada
 *  2. Possui medicamento controlado?
 *     Sim  → Farmacêutico confere lote/validade/SNGPC → guarda com chave
 *     Não  → Qual o tipo?
 *       MIP               → Confere lote/validade → armazena em prateleiras/gaveteiros
 *       Conveniência/Cosm → Etiqueta e abastece gavetas
 *  3. Sistema atualiza saldo e rastreabilidade → produto disponível para venda
 */
@Service
@Transactional
public class RecebimentoService {

    private final MercadoriaRepository repository;

    public RecebimentoService(MercadoriaRepository repository) {
        this.repository = repository;
    }

    // ── ETAPA 1: Recebedor/Estoquista registra a chegada ─────────────────────

    /**
     * Recebe e registra a mercadoria com base na nota fiscal.
     * Aciona automaticamente o fluxo correto conforme o tipo de produto.
     */
    public MercadoriaResponse registrarChegada(RegistrarChegadaRequest request) {
        Mercadoria m = new Mercadoria();
        m.setNomeProduto(request.nomeProduto());
        m.setNumeroLote(request.numeroLote());
        m.setDataValidade(request.dataValidade());
        m.setNumeroNotaFiscal(request.numeroNotaFiscal());
        m.setTipoProduto(request.tipoProduto());
        m.setStatus(StatusRecebimento.NOTA_FISCAL_REGISTRADA);

        m = repository.save(m);

        // O fluxo é determinado automaticamente conforme o tipo:
        // controlados → aguardam a ação do farmacêutico (não avançam sozinhos)
        // demais       → avançam imediatamente pelo fluxo do estoquista
        if (request.tipoProduto() != TipoProduto.MEDICAMENTO_CONTROLADO) {
            m = processarFluxoEstoquista(m);
        }

        return toResponse(m);
    }

    /**
     * Executa o caminho do Recebedor/Estoquista para produtos não-controlados.
     * Corresponde ao losango "Qual o tipo de produto?" do diagrama.
     */
    private Mercadoria processarFluxoEstoquista(Mercadoria m) {
        return switch (m.getTipoProduto()) {
            case MEDICAMENTO_COMUM_MIP -> {
                // "Conferir lote/validade e armazenar nas prateleiras ou gaveteiros"
                m.setStatus(StatusRecebimento.LOTE_VALIDADE_CONFERIDOS);
                m.setLocalizacaoArmazenagem("Prateleiras / Gaveteiros");
                yield finalizarNoSistema(m);
            }
            case CONVENIENCIA_COSMETICOS -> {
                // "Etiquetar e abastecer as gavetas"
                m.setStatus(StatusRecebimento.ETIQUETADO_E_ARMAZENADO);
                m.setLocalizacaoArmazenagem("Gavetas de conveniência");
                yield finalizarNoSistema(m);
            }
            // Controlados não devem cair aqui, mas tratamos defensivamente
            default -> m;
        };
    }

    // ── ETAPA 2: Farmacêutico confere medicamento controlado ─────────────────

    /**
     * Farmacêutico confere lote, validade e retém a via para o SNGPC.
     * Corresponde à caixa "Conferir lote, validade e reter via da nota para o SNGPC".
     */
    public MercadoriaResponse conferirControladoPeloFarmaceutico(
            Long id, ConferirControladoRequest request) {

        Mercadoria m = buscarPorId(id);
        validarTipo(m, TipoProduto.MEDICAMENTO_CONTROLADO,
                "Apenas medicamentos controlados passam pelo farmacêutico.");
        validarStatus(m, StatusRecebimento.NOTA_FISCAL_REGISTRADA,
                "Mercadoria já foi processada ou ainda não foi registrada.");

        m.setStatus(StatusRecebimento.CONFERIDO_PELO_FARMACEUTICO);
        m.setObservacoesFarmaceutico(request.observacoesFarmaceutico());

        return toResponse(repository.save(m));
    }

    /**
     * Farmacêutico guarda o medicamento no armário com chave.
     * Corresponde à caixa "Guardar medicamentos no armário com chave".
     */
    public MercadoriaResponse guardarComChave(Long id) {
        Mercadoria m = buscarPorId(id);
        validarStatus(m, StatusRecebimento.CONFERIDO_PELO_FARMACEUTICO,
                "O farmacêutico precisa conferir antes de guardar.");

        m.setStatus(StatusRecebimento.GUARDADO_COM_CHAVE);
        m.setLocalizacaoArmazenagem("Armário com chave (controlados)");

        m = finalizarNoSistema(m);
        return toResponse(repository.save(m));
    }

    // ── ETAPA 3: Sistema/Integração ──────────────────────────────────────────

    /**
     * Atualiza saldo em estoque e registra rastreabilidade (lote/validade).
     * Corresponde ao último nó antes de "Produtos disponíveis para venda".
     */
    private Mercadoria finalizarNoSistema(Mercadoria m) {
        m.setStatus(StatusRecebimento.DISPONIVEL_PARA_VENDA);
        return repository.save(m);
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    public List<MercadoriaResponse> listarTodas() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    public MercadoriaResponse buscarPorIdResponse(Long id) {
        return toResponse(buscarPorId(id));
    }

    public List<MercadoriaResponse> listarPorStatus(StatusRecebimento status) {
        return repository.findByStatus(status).stream().map(this::toResponse).toList();
    }

    public List<MercadoriaResponse> listarPorTipo(TipoProduto tipo) {
        return repository.findByTipoProduto(tipo).stream().map(this::toResponse).toList();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Mercadoria buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mercadoria não encontrada: " + id));
    }

    private void validarStatus(Mercadoria m, StatusRecebimento esperado, String msg) {
        if (m.getStatus() != esperado) {
            throw new IllegalStateException(msg + " Status atual: " + m.getStatus());
        }
    }

    private void validarTipo(Mercadoria m, TipoProduto esperado, String msg) {
        if (m.getTipoProduto() != esperado) {
            throw new IllegalArgumentException(msg + " Tipo atual: " + m.getTipoProduto());
        }
    }

    private MercadoriaResponse toResponse(Mercadoria m) {
        return new MercadoriaResponse(
                m.getId(),
                m.getNomeProduto(),
                m.getNumeroLote(),
                m.getDataValidade(),
                m.getNumeroNotaFiscal(),
                m.getTipoProduto(),
                m.getStatus(),
                m.getLocalizacaoArmazenagem(),
                m.getObservacoesFarmaceutico(),
                m.getCriadoEm(),
                m.getAtualizadoEm()
        );
    }
}
