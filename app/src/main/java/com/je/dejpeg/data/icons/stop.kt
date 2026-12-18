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
val stop: ImageVector
    get() {
        if (_stop != null) {
            return _stop!!
        }
        _stop =
            ImageVector.Builder(
                name = "stop",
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
                        moveTo(5.15f, 15.7f)
                        verticalLineTo(8.3f)
                        quadToRelative(0f, -1.33f, 0.91f, -2.24f)
                        reflectiveQuadTo(8.3f, 5.15f)
                        horizontalLineToRelative(7.4f)
                        quadToRelative(1.33f, 0f, 2.24f, 0.91f)
                        quadToRelative(0.91f, 0.91f, 0.91f, 2.24f)
                        verticalLineToRelative(7.4f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(8.3f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(5.15f, 15.7f)
                        close()
                    }
                }
                .build()
        return _stop!!
    }

private var _stop: ImageVector? = null
