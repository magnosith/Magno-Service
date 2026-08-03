package com.hyperxtechservice.magnoservice.core.export

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

actual class ShareController {
    @OptIn(ExperimentalForeignApi::class)
    actual suspend fun compartilhar(bytes: ByteArray, nomeArquivo: String, mimeType: String) {
        withContext(Dispatchers.Main) {
            val caminho = NSTemporaryDirectory() + nomeArquivo
            val nsData: NSData = bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
            }
            nsData.writeToFile(caminho, atomically = true)

            val url = NSURL.fileURLWithPath(caminho)
            val activityController = UIActivityViewController(activityItems = listOf(url), applicationActivities = null)

            val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
            rootViewController?.presentViewController(activityController, animated = true, completion = null)
        }
    }
}
