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
val content_copy: ImageVector
    get() {
        if (_content_copy != null) {
            return _content_copy!!
        }
        _content_copy =
            ImageVector.Builder(
                name = "content_copy",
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
                        moveTo(9.88f, 18.27f)
                        quadToRelative(-1.32f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(6.73f, 15.13f)
                        verticalLineTo(3.72f)
                        quadTo(6.73f, 2.4f, 7.64f, 1.49f)
                        reflectiveQuadTo(9.88f, 0.57f)
                        horizontalLineToRelative(8.4f)
                        quadToRelative(1.32f, 0f, 2.24f, 0.91f)
                        reflectiveQuadToRelative(0.91f, 2.24f)
                        verticalLineToRelative(11.4f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(9.88f)
                        close()
                        moveTo(4.73f, 23.43f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(1.58f, 20.27f)
                        verticalLineTo(7.3f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        quadTo(2.5f, 5.72f, 3.15f, 5.72f)
                        reflectiveQuadTo(4.26f, 6.19f)
                        quadTo(4.73f, 6.65f, 4.73f, 7.3f)
                        verticalLineTo(20.27f)
                        horizontalLineTo(14.7f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        quadToRelative(0.46f, 0.46f, 0.46f, 1.11f)
                        reflectiveQuadToRelative(-0.46f, 1.11f)
                        quadToRelative(-0.46f, 0.46f, -1.11f, 0.46f)
                        horizontalLineTo(4.73f)
                        close()
                    }
                }
                .build()
        return _content_copy!!
    }

private var _content_copy: ImageVector? = null
