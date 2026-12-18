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
val compare: ImageVector
    get() {
        if (_compare != null) {
            return _compare!!
        }
        _compare =
            ImageVector.Builder(
                name = "compare",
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
                        moveTo(9.63f, 21.85f)
                        horizontalLineTo(5.3f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(2.15f, 18.7f)
                        verticalLineTo(5.3f)
                        quadToRelative(0f, -1.33f, 0.91f, -2.24f)
                        reflectiveQuadTo(5.3f, 2.15f)
                        horizontalLineTo(9.63f)
                        verticalLineTo(1.4f)
                        quadToRelative(0f, -0.5f, 0.35f, -0.84f)
                        quadTo(10.33f, 0.22f, 10.82f, 0.22f)
                        reflectiveQuadToRelative(0.84f, 0.34f)
                        reflectiveQuadTo(12f, 1.42f)
                        verticalLineTo(22.6f)
                        quadToRelative(0f, 0.5f, -0.34f, 0.84f)
                        reflectiveQuadToRelative(-0.84f, 0.34f)
                        reflectiveQuadTo(9.98f, 23.43f)
                        reflectiveQuadTo(9.63f, 22.58f)
                        verticalLineTo(21.85f)
                        close()
                        moveTo(5.28f, 17.7f)
                        horizontalLineTo(9.63f)
                        verticalLineTo(12.45f)
                        lineTo(5.28f, 17.7f)
                        close()
                        moveToRelative(9.1f, 4.15f)
                        verticalLineToRelative(-9.4f)
                        lineToRelative(4.32f, 5.18f)
                        verticalLineTo(5.3f)
                        horizontalLineTo(14.38f)
                        verticalLineTo(2.15f)
                        horizontalLineTo(18.7f)
                        quadToRelative(1.33f, 0f, 2.24f, 0.91f)
                        quadToRelative(0.91f, 0.91f, 0.91f, 2.24f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(14.38f)
                        close()
                    }
                }
                .build()
        return _compare!!
    }

private var _compare: ImageVector? = null
