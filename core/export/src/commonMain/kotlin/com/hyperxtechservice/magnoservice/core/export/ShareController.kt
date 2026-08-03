package com.hyperxtechservice.magnoservice.core.export

/** Aciona o share sheet nativo da plataforma (WhatsApp, e-mail, etc. já aparecem ali automaticamente). */
expect class ShareController {
    suspend fun compartilhar(bytes: ByteArray, nomeArquivo: String, mimeType: String)
}

object MimeTypes {
    const val PNG = "image/png"
    const val PDF = "application/pdf"
}
