package ru.playlistmaker.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.caverock.androidsvg.SVG

/** Renders the original exported Figma asset while preserving its intrinsic proportions. */
@Composable
fun FigmaIcon(asset: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val picture = remember(asset) { SVG.getFromAsset(context.assets, "figma/$asset.svg").renderToPicture() }
    Canvas(modifier) {
        drawIntoCanvas { canvas ->
            val native = canvas.nativeCanvas
            val scale = minOf(size.width / picture.width, size.height / picture.height)
            native.save()
            native.translate((size.width - picture.width * scale) / 2, (size.height - picture.height * scale) / 2)
            native.scale(scale, scale)
            native.drawPicture(picture)
            native.restore()
        }
    }
}
