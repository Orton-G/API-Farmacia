package com.farmacia.recebimento.enums;

/**
 * Tipos de produto conforme o fluxo de recebimento.
 * Determina o caminho de armazenagem quando não há medicamentos controlados.
 */
public enum TipoProduto {

    /** Medicamento Isento de Prescrição — vai para prateleiras/gaveteiros */
    MEDICAMENTO_COMUM_MIP,

    /** Conveniência ou cosméticos — etiquetados e armazenados em gavetas */
    CONVENIENCIA_COSMETICOS,

    /** Medicamento controlado — exige atenção do farmacêutico e SNGPC */
    MEDICAMENTO_CONTROLADO
}
