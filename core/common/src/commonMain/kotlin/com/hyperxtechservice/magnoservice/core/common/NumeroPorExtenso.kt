package com.hyperxtechservice.magnoservice.core.common

import kotlin.math.round

private val UNIDADES = arrayOf("", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove")
private val DEZ_A_DEZENOVE = arrayOf(
    "dez", "onze", "doze", "treze", "quatorze", "quinze",
    "dezesseis", "dezessete", "dezoito", "dezenove"
)
private val DEZENAS = arrayOf(
    "", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa"
)
private val CENTENAS = arrayOf(
    "", "cento", "duzentos", "trezentos", "quatrocentos", "quinhentos",
    "seiscentos", "setecentos", "oitocentos", "novecentos"
)
private val ESCALAS = listOf("" to "", "mil" to "mil", "milhão" to "milhões", "bilhão" to "bilhões")

private fun grupoPorExtenso(numero: Int): String {
    if (numero == 0) return ""
    if (numero == 100) return "cem"
    val centena = numero / 100
    val resto = numero % 100
    val partes = mutableListOf<String>()
    if (centena > 0) partes += CENTENAS[centena]
    if (resto > 0) {
        if (partes.isNotEmpty()) partes += "e"
        when {
            resto < 10 -> partes += UNIDADES[resto]
            resto < 20 -> partes += DEZ_A_DEZENOVE[resto - 10]
            else -> {
                val dezena = resto / 10
                val unidade = resto % 10
                if (unidade == 0) {
                    partes += DEZENAS[dezena]
                } else {
                    partes += DEZENAS[dezena]
                    partes += "e"
                    partes += UNIDADES[unidade]
                }
            }
        }
    }
    return partes.joinToString(" ")
}

/** Converte um inteiro não negativo em texto por extenso em português. */
private fun inteiroPorExtenso(numero: Long): String {
    if (numero == 0L) return "zero"
    val grupos = mutableListOf<Int>()
    var restante = numero
    while (restante > 0) {
        grupos += (restante % 1000).toInt()
        restante /= 1000
    }

    val partes = mutableListOf<String>()
    var ultimoValor = 0
    for (i in grupos.indices.reversed()) {
        val valor = grupos[i]
        if (valor == 0) continue
        val (singular, plural) = ESCALAS.getOrElse(i) { "" to "" }
        val texto = if (i == 1 && valor == 1) "" else grupoPorExtenso(valor)
        val escala = if (i == 0) "" else if (valor == 1) singular else plural
        partes += if (escala.isNotEmpty()) "$texto $escala".trim() else texto
        ultimoValor = valor
    }

    if (partes.size == 1) return partes[0]
    return if (ultimoValor < 100 || ultimoValor % 100 == 0) {
        partes.dropLast(1).joinToString(", ") + " e " + partes.last()
    } else {
        partes.joinToString(", ")
    }
}

/**
 * Converte um valor monetário em texto por extenso em português, em maiúsculas
 * (ex.: 3050.0 -> "TRÊS MIL E CINQUENTA REAIS").
 */
fun valorPorExtenso(valor: Double): String {
    val centavosTotais = round(valor * 100).toLong().coerceAtLeast(0)
    val reais = centavosTotais / 100
    val centavos = centavosTotais % 100

    val partes = mutableListOf<String>()
    if (reais > 0 || centavos == 0L) {
        val palavraReal = if (reais == 1L) "real" else "reais"
        partes += "${inteiroPorExtenso(reais)} $palavraReal"
    }
    if (centavos > 0) {
        val palavraCentavo = if (centavos == 1L) "centavo" else "centavos"
        partes += "${inteiroPorExtenso(centavos)} $palavraCentavo"
    }
    return partes.joinToString(" e ").uppercase()
}
