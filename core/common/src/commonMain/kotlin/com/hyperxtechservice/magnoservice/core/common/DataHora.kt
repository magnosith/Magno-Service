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
