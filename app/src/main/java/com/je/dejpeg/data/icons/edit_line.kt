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
val edit_line: ImageVector
    get() {
        if (_edit_line != null) {
            return _edit_line!!
        }
        _edit_line =
            ImageVector.Builder(
                name = "edit_line",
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
                        moveTo(10.9f, 21.85f)
                        lineToRelative(2.58f, -2.58f)
                        horizontalLineToRelative(8.1f)
                        quadToRelative(0.52f, 0f, 0.9f, 0.38f)
                        reflectiveQuadToRelative(0.38f, 0.9f)
                        reflectiveQuadToRelative(-0.38f, 0.91f)
                        reflectiveQuadToRelative(-0.9f, 0.39f)
                        horizontalLineTo(10.9f)
                        close()
                        moveTo(17.05f, 8.38f)
                        lineTo(18.45f, 7f)
                        lineTo(17.03f, 5.55f)
                        lineTo(15.6f, 6.95f)
                        lineToRelative(1.45f, 1.43f)
                        close()
                        moveTo(2.15f, 20.27f)
                        verticalLineTo(17.3f)
                        quadToRelative(0f, -0.63f, 0.24f, -1.2f)
                        reflectiveQuadTo(3.08f, 15.08f)
                        lineTo(15.3f, 2.85f)
                        quadTo(15.65f, 2.5f, 16.09f, 2.32f)
                        reflectiveQuadTo(17f, 2.15f)
                        quadToRelative(0.45f, 0f, 0.91f, 0.18f)
                        reflectiveQuadToRelative(0.81f, 0.52f)
                        lineToRelative(2.45f, 2.4f)
                        quadTo(21.53f, 5.6f, 21.7f, 6.06f)
                        quadTo(21.88f, 6.52f, 21.88f, 7f)
                        quadToRelative(0f, 0.47f, -0.17f, 0.93f)
                        reflectiveQuadToRelative(-0.53f, 0.8f)
                        lineTo(8.98f, 20.93f)
                        quadTo(8.53f, 21.38f, 7.95f, 21.61f)
                        reflectiveQuadToRelative(-1.2f, 0.24f)
                        horizontalLineTo(3.73f)
                        quadToRelative(-0.65f, 0f, -1.11f, -0.46f)
                        quadTo(2.15f, 20.93f, 2.15f, 20.27f)
                        close()
                    }
                }
                .build()
        return _edit_line!!
    }

private var _edit_line: ImageVector? = null
