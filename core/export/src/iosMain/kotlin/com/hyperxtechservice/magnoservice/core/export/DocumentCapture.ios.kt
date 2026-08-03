package com.hyperxtechservice.magnoservice.core.export

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIGraphicsPDFRenderer
import platform.UIKit.UIGraphicsPDFRendererContext
import platform.UIKit.UIGraphicsPDFRendererFormat
import platform.UIKit.UIImage

actual fun ImageBitmap.encodeToPngBytes(): ByteArray {
    val skiaImage = Image.makeFromBitmap(asSkiaBitmap())
    val data = skiaImage.encodeToData(EncodedImageFormat.PNG)
        ?: error("Não foi possível codificar a imagem em PNG")
    return data.bytes
}

@OptIn(ExperimentalForeignApi::class)
actual fun pngBytesToPdfBytes(pngBytes: ByteArray, widthPx: Int, heightPx: Int): ByteArray {
    val nsData: NSData = pngBytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = pngBytes.size.toULong())
    }
    val uiImage = UIImage(data = nsData)

    val format = UIGraphicsPDFRendererFormat()
    val renderer = UIGraphicsPDFRenderer(bounds = CGRectMake(0.0, 0.0, widthPx.toDouble(), heightPx.toDouble()), format = format)

    val pdfData = renderer.PDFDataWithActions { context: UIGraphicsPDFRendererContext? ->
        context?.beginPage()
        uiImage.drawInRect(CGRectMake(0.0, 0.0, widthPx.toDouble(), heightPx.toDouble()))
    }

    return pdfData.toByteArray()
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    val bytes = ByteArray(size)
    if (size > 0) {
        bytes.usePinned { pinned ->
            platform.posix.memcpy(pinned.addressOf(0), this.bytes, length)
        }
    }
    return bytes
}
