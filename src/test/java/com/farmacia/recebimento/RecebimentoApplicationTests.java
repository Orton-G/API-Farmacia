package com.farmacia.recebimento;

import com.farmacia.recebimento.dto.MercadoriaDTO.*;
import com.farmacia.recebimento.enums.StatusRecebimento;
import com.farmacia.recebimento.enums.TipoProduto;
import com.farmacia.recebimento.service.RecebimentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RecebimentoApplicationTests {

    @Autowired
    RecebimentoService service;

    private RegistrarChegadaRequest buildRequest(TipoProduto tipo) {
        return new RegistrarChegadaRequest(
                "Produto Teste",
                "LOTE-001",
                LocalDate.now().plusYears(1),
                "NF-2024-001",
                tipo
        );
    }

    @Test
    void fluxo_MIP_deveFinalizarDisponivel() {
        MercadoriaResponse resp = service.registrarChegada(buildRequest(TipoProduto.MEDICAMENTO_COMUM_MIP));
        assertEquals(StatusRecebimento.DISPONIVEL_PARA_VENDA, resp.status());
        assertTrue(resp.localizacaoArmazenagem().contains("Prateleiras"));
    }

    @Test
    void fluxo_Conveniencia_deveFinalizarDisponivel() {
        MercadoriaResponse resp = service.registrarChegada(buildRequest(TipoProduto.CONVENIENCIA_COSMETICOS));
        assertEquals(StatusRecebimento.DISPONIVEL_PARA_VENDA, resp.status());
        assertTrue(resp.localizacaoArmazenagem().contains("Gavetas"));
    }

    @Test
    void fluxo_Controlado_devePassarPeloFarmaceutico() {
        // 1. Registra chegada — fica em NOTA_FISCAL_REGISTRADA (aguarda farmacêutico)
        MercadoriaResponse chegada = service.registrarChegada(buildRequest(TipoProduto.MEDICAMENTO_CONTROLADO));
        assertEquals(StatusRecebimento.NOTA_FISCAL_REGISTRADA, chegada.status());

        // 2. Farmacêutico confere
        MercadoriaResponse conferido = service.conferirControladoPeloFarmaceutico(
                chegada.id(),
                new ConferirControladoRequest("Via retida para SNGPC. Lote e validade OK.")
        );
        assertEquals(StatusRecebimento.CONFERIDO_PELO_FARMACEUTICO, conferido.status());

        // 3. Farmacêutico guarda com chave → sistema finaliza
        MercadoriaResponse guardado = service.guardarComChave(chegada.id());
        assertEquals(StatusRecebimento.DISPONIVEL_PARA_VENDA, guardado.status());
        assertTrue(guardado.localizacaoArmazenagem().contains("chave"));
    }

    @Test
    void guardadoSemConferencia_deveLancarErro() {
        MercadoriaResponse chegada = service.registrarChegada(buildRequest(TipoProduto.MEDICAMENTO_CONTROLADO));
        assertThrows(IllegalStateException.class, () -> service.guardarComChave(chegada.id()));
    }
}
