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
    TRANSFERENCIA("Transferência bancária")
}

enum class ParcelasCartao(val rotulo: String) {
    A_VISTA("À vista"),
    VEZES_2("2x"),
    VEZES_3("3x"),
    VEZES_4("4x"),
    VEZES_5("5x"),
    VEZES_6("6x"),
    VEZES_7("7x"),
    VEZES_8("8x"),
    VEZES_9("9x"),
    VEZES_10("10x"),
    VEZES_12("12x")
}
