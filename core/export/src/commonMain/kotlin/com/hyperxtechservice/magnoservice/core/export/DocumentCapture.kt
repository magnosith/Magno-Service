package com.hyperxtechservice.magnoservice.core.export

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer

/** Encapsula a captura de um composable (o preview do documento) em bytes de imagem PNG ou PDF. */
class DocumentCaptureController internal constructor(private val graphicsLayer: GraphicsLayer) {

    /** Aplique este modifier na raiz do composable que deve ser capturado. */
    val captureModifier: Modifier = Modifier.drawWithContent {
        graphicsLayer.record { this@drawWithContent.drawContent() }
        drawLayer(graphicsLayer)
    }

    suspend fun capturarComoImagemBitmap(): ImageBitmap = graphicsLayer.toImageBitmap()

    suspend fun capturarComoPng(): ByteArray = capturarComoImagemBitmap().encodeToPngBytes()

    suspend fun capturarComoPdf(): ByteArray {
        val bitmap = capturarComoImagemBitmap()
        val png = bitmap.encodeToPngBytes()
        return pngBytesToPdfBytes(png, bitmap.width, bitmap.height)
    }
}

@Composable
fun rememberDocumentCaptureController(): DocumentCaptureController {
    val layer = rememberGraphicsLayer()
    return remember(layer) { DocumentCaptureController(layer) }
}

/** Codifica um ImageBitmap capturado em bytes PNG. */
expect fun ImageBitmap.encodeToPngBytes(): ByteArray

/** Converte uma imagem PNG (já com o tamanho final desejado) em um PDF de uma página. */
expect fun pngBytesToPdfBytes(pngBytes: ByteArray, widthPx: Int, heightPx: Int): ByteArray
