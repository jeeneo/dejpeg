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
val chevron_backward: ImageVector
    get() {
        if (_chevron_backward != null) {
            return _chevron_backward!!
        }
        _chevron_backward =
            ImageVector.Builder(
                name = "chevron_backward",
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
                        moveTo(11.6f, 12f)
                        lineToRelative(3.5f, 3.5f)
                        quadToRelative(0.45f, 0.45f, 0.45f, 1.1f)
                        reflectiveQuadTo(15.1f, 17.7f)
                        reflectiveQuadTo(14f, 18.15f)
                        reflectiveQuadTo(12.9f, 17.7f)
                        lineTo(8.33f, 13.13f)
                        quadTo(8.1f, 12.9f, 7.98f, 12.6f)
                        reflectiveQuadTo(7.85f, 12f)
                        reflectiveQuadTo(7.98f, 11.4f)
                        reflectiveQuadTo(8.33f, 10.88f)
                        lineTo(12.9f, 6.3f)
                        quadTo(13.35f, 5.85f, 14f, 5.85f)
                        reflectiveQuadTo(15.1f, 6.3f)
                        reflectiveQuadToRelative(0.45f, 1.1f)
                        reflectiveQuadTo(15.1f, 8.5f)
                        lineTo(11.6f, 12f)
                        close()
                    }
                }
                .build()
        return _chevron_backward!!
    }

private var _chevron_backward: ImageVector? = null
