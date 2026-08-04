package com.hyperxtechservice.magnoservice.core.common

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Formata um instante como "dd/MM/yyyy às HH:mm" no fuso horário local do dispositivo. */
fun formatarDataHora(instante: Instant): String {
    val local = instante.toLocalDateTime(TimeZone.currentSystemDefault())
    val dia = local.dayOfMonth.toString().padStart(2, '0')
    val mes = local.monthNumber.toString().padStart(2, '0')
    val hora = local.hour.toString().padStart(2, '0')
    val minuto = local.minute.toString().padStart(2, '0')
    return "$dia/$mes/${local.year} às $hora:$minuto"
}

private val MESES_POR_EXTENSO = listOf(
    "janeiro", "fevereiro", "março", "abril", "maio", "junho",
    "julho", "agosto", "setembro", "outubro", "novembro", "dezembro"
)

/** Formata um instante como "Cidade, dia de mês de ano." (ex.: "Manaus, 3 de agosto de 2026."). */
fun formatarDataPorExtenso(instante: Instant, cidade: String = "Manaus"): String {
    val local = instante.toLocalDateTime(TimeZone.currentSystemDefault())
    val mes = MESES_POR_EXTENSO[local.monthNumber - 1]
    return "$cidade, ${local.dayOfMonth} de $mes de ${local.year}."
}
