package com.hyperxtechservice.magnoservice.core.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

actual class ShareController(private val context: Context) {
    actual suspend fun compartilhar(bytes: ByteArray, nomeArquivo: String, mimeType: String) {
        withContext(Dispatchers.IO) {
            val pastaCompartilhada = File(context.cacheDir, "documentos_compartilhados").apply { mkdirs() }
            val arquivo = File(pastaCompartilhada, nomeArquivo)
            arquivo.writeBytes(bytes)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", arquivo)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Compartilhar documento").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}
