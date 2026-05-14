package com.farmacia.recebimento.enums;

/**
 * Representa cada etapa do fluxo de recebimento de mercadoria.
 */
public enum StatusRecebimento {

    /** Mercadoria chegou à farmácia */
    MERCADORIA_CHEGOU,

    /** Nota fiscal registrada pelo recebedor/estoquista */
    NOTA_FISCAL_REGISTRADA,

    /** Lote e validade conferidos; aguardando armazenagem (MIP) */
    LOTE_VALIDADE_CONFERIDOS,

    /** Produto etiquetado e armazenado (conveniência/cosméticos) */
    ETIQUETADO_E_ARMAZENADO,

    /** Farmacêutico conferiu lote/validade e reteve via para SNGPC */
    CONFERIDO_PELO_FARMACEUTICO,

    /** Medicamento controlado guardado em armário com chave */
    GUARDADO_COM_CHAVE,

    /** Saldo e rastreabilidade atualizados no sistema */
    DISPONIVEL_PARA_VENDA
}
