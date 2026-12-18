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
val check_box_outline_blank: ImageVector
    get() {
        if (_check_box_outline_blank != null) {
            return _check_box_outline_blank!!
        }
        _check_box_outline_blank =
            ImageVector.Builder(
                name = "check_box_outline_blank",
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
                        moveToRelative(0f, -3.15f)
                        horizontalLineTo(18.7f)
                        verticalLineTo(5.3f)
                        horizontalLineTo(5.3f)
                        verticalLineTo(18.7f)
                        close()
                    }
                }
                .build()
        return _check_box_outline_blank!!
    }

private var _check_box_outline_blank: ImageVector? = null
