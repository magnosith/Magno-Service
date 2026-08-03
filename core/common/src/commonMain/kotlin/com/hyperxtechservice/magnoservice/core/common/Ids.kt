package com.hyperxtechservice.magnoservice.core.common

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Identificador interno único de um registro (cliente, documento, etc). Não é o número visível ao cliente. */
@OptIn(ExperimentalUuidApi::class)
fun novoId(): String = Uuid.random().toString()

/** Número sequencial legível exibido no documento, ex: "REC-0007". */
fun formatarNumeroDocumento(tipo: DocType, sequencial: Long): String {
    val sequencia = sequencial.toString().padStart(4, '0')
    return "${tipo.prefixoNumero}-$sequencia"
}
