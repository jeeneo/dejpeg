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
val check_box: ImageVector
    get() {
        if (_check_box != null) {
            return _check_box!!
        }
        _check_box =
            ImageVector.Builder(
                name = "check_box",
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
                        moveTo(10.53f, 12.63f)
                        lineTo(9f, 11.13f)
                        quadTo(8.58f, 10.7f, 7.96f, 10.71f)
                        quadTo(7.35f, 10.73f, 6.93f, 11.15f)
                        quadTo(6.5f, 11.58f, 6.5f, 12.18f)
                        reflectiveQuadTo(6.93f, 13.2f)
                        lineTo(9.4f, 15.7f)
                        quadToRelative(0.47f, 0.48f, 1.13f, 0.48f)
                        reflectiveQuadTo(11.65f, 15.7f)
                        lineToRelative(5.28f, -5.3f)
                        quadTo(17.35f, 9.98f, 17.34f, 9.36f)
                        reflectiveQuadTo(16.9f, 8.32f)
                        reflectiveQuadTo(15.88f, 7.9f)
                        quadToRelative(-0.6f, 0f, -1.02f, 0.43f)
                        lineToRelative(-4.33f, 4.3f)
                        close()
                        moveTo(5.3f, 21.85f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(2.15f, 18.7f)
                        verticalLineTo(5.3f)
                        quadToRelative(0f, -1.33f, 0.91f, -2.24f)
                        reflectiveQuadTo(5.3f, 2.15f)
                        horizontalLineTo(18.7f)
                        quadToRelative(1.33f, 0f, 2.24f, 0.91f)
                        quadToRelative(0.91f, 0.91f, 0.91f, 2.24f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(5.3f)
                        close()
                    }
                }
                .build()
        return _check_box!!
    }

private var _check_box: ImageVector? = null
