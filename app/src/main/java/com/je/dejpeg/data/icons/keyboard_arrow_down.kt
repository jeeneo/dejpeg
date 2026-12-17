package com.je.dejpeg.data.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val keyboard_arrow_down: ImageVector
    get() {
        if (_keyboard_arrow_down != null) {
            return _keyboard_arrow_down!!
        }
        _keyboard_arrow_down =
            ImageVector.Builder(
                name = "keyboard_arrow_down",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.NonZero,
                    ) {
                        moveTo(11.4f, 15.43f)
                        quadTo(11.1f, 15.3f, 10.88f, 15.08f)
                        lineTo(6.3f, 10.5f)
                        quadTo(5.85f, 10.05f, 5.85f, 9.4f)
                        reflectiveQuadTo(6.3f, 8.3f)
                        reflectiveQuadTo(7.4f, 7.85f)
                        reflectiveQuadTo(8.5f, 8.3f)
                        lineTo(12f, 11.8f)
                        lineTo(15.5f, 8.3f)
                        quadTo(15.95f, 7.85f, 16.6f, 7.85f)
                        reflectiveQuadTo(17.7f, 8.3f)
                        reflectiveQuadToRelative(0.45f, 1.1f)
                        reflectiveQuadTo(17.7f, 10.5f)
                        lineToRelative(-4.57f, 4.57f)
                        quadTo(12.9f, 15.3f, 12.6f, 15.43f)
                        reflectiveQuadTo(12f, 15.55f)
                        reflectiveQuadTo(11.4f, 15.43f)
                        close()
                    }
                }
                .build()
        return _keyboard_arrow_down!!
    }

private var _keyboard_arrow_down: ImageVector? = null
