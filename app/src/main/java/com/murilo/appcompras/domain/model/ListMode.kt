package com.murilo.appcompras.domain.model

enum class ListMode {
    /**
     * Foco Financeiro: Compras centralizadas por 1 ou 2 pessoas.
     * Exige inserção de preço real, calcula divisão proporcional (split),
     * repassa centavos de dízima ao admin e gera Pix Copia e Cola / QR Code.
     */
    COMPRA_CENTRALIZADA,

    /**
     * Foco Logístico: Eventos colaborativos (potluck/churrasco).
     * Preço não é obrigatório. Participantes assumem itens ("Eu levo"),
     * gerando bloqueio exclusivo e checklist pessoal.
     */
    MESA_PARTILHADA
}
