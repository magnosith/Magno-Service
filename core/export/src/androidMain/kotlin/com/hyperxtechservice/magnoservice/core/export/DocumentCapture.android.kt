package com.hyperxtechservice.magnoservice.core.export

import android.graphics.Bitmap
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.ByteArrayOutputStream

actual fun ImageBitmap.encodeToPngBytes(): ByteArray {
    val stream = ByteArrayOutputStream()
    asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, stream)
    return stream.toByteArray()
}

actual fun pngBytesToPdfBytes(pngBytes: ByteArray, widthPx: Int, heightPx: Int): ByteArray {
    val bitmap = android.graphics.BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
    val document = PdfDocument()
    val page = document.startPage(PdfDocument.PageInfo.Builder(widthPx, heightPx, 1).create())
    page.canvas.drawBitmap(bitmap, 0f, 0f, null)
    document.finishPage(page)
    val stream = ByteArrayOutputStream()
    document.writeTo(stream)
    document.close()
    return stream.toByteArray()
}
