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
val remove: ImageVector
    get() {
        if (_remove != null) {
            return _remove!!
        }
        _remove =
            ImageVector.Builder(
                name = "remove",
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
                        moveTo(5.73f, 13.58f)
                        quadToRelative(-0.65f, 0f, -1.11f, -0.46f)
                        reflectiveQuadTo(4.15f, 12f)
                        reflectiveQuadTo(4.61f, 10.89f)
                        quadTo(5.08f, 10.43f, 5.73f, 10.43f)
                        horizontalLineTo(18.28f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadTo(19.85f, 12f)
                        reflectiveQuadToRelative(-0.46f, 1.11f)
                        reflectiveQuadToRelative(-1.11f, 0.46f)
                        horizontalLineTo(5.73f)
                        close()
                    }
                }
                .build()
        return _remove!!
    }

private var _remove: ImageVector? = null
