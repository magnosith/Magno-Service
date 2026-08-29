package com.hyperxtechservice.magnoservice.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput

/** Estado de um desenho de assinatura: lista de traços, cada um uma sequência de pontos. */
class SignaturePadState {
    val tracos = mutableStateListOf<androidx.compose.runtime.snapshots.SnapshotStateList<Offset>>()

    val vazio: Boolean get() = tracos.isEmpty()

    fun limpar() {
        tracos.clear()
    }
}

@Composable
fun rememberSignaturePadState(): SignaturePadState = remember { SignaturePadState() }

/** Superfície transparente onde o usuário desenha a assinatura com o dedo/mouse. */
@Composable
fun SignaturePad(
    state: SignaturePadState,
    modifier: Modifier = Modifier,
    corTraco: Color = Color.Black,
    espessuraTraco: Float = 5f
) {
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            var tracoAtual: androidx.compose.runtime.snapshots.SnapshotStateList<Offset>? = null
            detectDragGestures(
                onDragStart = { offset ->
                    val novoTraco = mutableStateListOf(offset)
                    state.tracos += novoTraco
                    tracoAtual = novoTraco
                },
                onDrag = { change, _ ->
                    tracoAtual?.add(change.position)
                },
                onDragEnd = { tracoAtual = null }
            )
        }
    ) {
        state.tracos.forEach { pontos ->
            if (pontos.size > 1) {
                val caminho = Path().apply {
                    moveTo(pontos.first().x, pontos.first().y)
                    for (indice in 1 until pontos.size) {
                        lineTo(pontos[indice].x, pontos[indice].y)
                    }
                }
                drawPath(
                    path = caminho,
                    color = corTraco,
                    style = Stroke(width = espessuraTraco, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            } else if (pontos.size == 1) {
                drawCircle(color = corTraco, radius = espessuraTraco / 2, center = pontos.first())
            }
        }
    }
}
