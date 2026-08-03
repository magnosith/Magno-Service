package com.hyperxtechservice.magnoservice.core.designsystem.components

import androidx.compose.ui.graphics.ImageBitmap

/** Decodifica bytes de imagem (PNG/JPEG) para uso em Image(bitmap = ...). */
expect fun decodeImageBitmap(bytes: ByteArray): ImageBitmap
