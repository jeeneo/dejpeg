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
val play_arrow: ImageVector
    get() {
        if (_play_arrow != null) {
            return _play_arrow!!
        }
        _play_arrow =
            ImageVector.Builder(
                name = "play_arrow",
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
                        moveTo(7.15f, 17.65f)
                        verticalLineTo(6.35f)
                        quadToRelative(0f, -0.7f, 0.47f, -1.14f)
                        reflectiveQuadTo(8.73f, 4.77f)
                        quadToRelative(0.2f, 0f, 0.43f, 0.05f)
                        reflectiveQuadTo(9.58f, 5f)
                        lineToRelative(8.9f, 5.67f)
                        quadToRelative(0.35f, 0.22f, 0.54f, 0.59f)
                        reflectiveQuadTo(19.2f, 12f)
                        reflectiveQuadToRelative(-0.19f, 0.74f)
                        quadToRelative(-0.19f, 0.36f, -0.54f, 0.59f)
                        lineTo(9.58f, 19f)
                        quadToRelative(-0.2f, 0.13f, -0.43f, 0.18f)
                        reflectiveQuadTo(8.73f, 19.23f)
                        quadToRelative(-0.63f, 0f, -1.1f, -0.44f)
                        reflectiveQuadTo(7.15f, 17.65f)
                        close()
                    }
                }
                .build()
        return _play_arrow!!
    }

private var _play_arrow: ImageVector? = null
