package com.hyperxtechservice.magnoservice.core.common

enum class DocType(val prefixoNumero: String, val rotulo: String) {
    RECIBO(prefixoNumero = "REC", rotulo = "Recibo"),
    ORCAMENTO(prefixoNumero = "ORC", rotulo = "Orçamento"),
    LAUDO(prefixoNumero = "LAU", rotulo = "Laudo")
}

enum class FormaPagamento(val rotulo: String) {
    DINHEIRO("Dinheiro"),
    PIX("Pix"),
    CARTAO_CREDITO("Cartão de crédito"),
    CARTAO_DEBITO("Cartão de débito"),
    TRANSFERENCIA("Transferência bancária"),
    BOLETO("Boleto"),
    OUTRO("Outro")
}
