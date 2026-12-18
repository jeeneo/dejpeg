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
val open_in_new: ImageVector
    get() {
        if (_open_in_new != null) {
            return _open_in_new!!
        }
        _open_in_new =
            ImageVector.Builder(
                name = "open_in_new",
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
                        horizontalLineToRelative(5.13f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadTo(12f, 3.72f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        reflectiveQuadTo(10.43f, 5.3f)
                        horizontalLineTo(5.3f)
                        verticalLineTo(18.7f)
                        horizontalLineTo(18.7f)
                        verticalLineTo(13.58f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        reflectiveQuadTo(20.28f, 12f)
                        reflectiveQuadToRelative(1.11f, 0.46f)
                        quadToRelative(0.46f, 0.46f, 0.46f, 1.11f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(5.3f)
                        close()
                        moveTo(18.7f, 7.47f)
                        lineToRelative(-7.15f, 7.15f)
                        quadToRelative(-0.45f, 0.45f, -1.07f, 0.44f)
                        reflectiveQuadTo(9.4f, 14.6f)
                        reflectiveQuadTo(8.95f, 13.51f)
                        reflectiveQuadTo(9.4f, 12.43f)
                        lineTo(16.53f, 5.3f)
                        horizontalLineTo(15.58f)
                        quadToRelative(-0.65f, 0f, -1.11f, -0.46f)
                        quadTo(14f, 4.38f, 14f, 3.72f)
                        reflectiveQuadTo(14.46f, 2.61f)
                        reflectiveQuadTo(15.58f, 2.15f)
                        horizontalLineToRelative(4.7f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadToRelative(0.46f, 1.11f)
                        verticalLineToRelative(4.7f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        reflectiveQuadTo(20.28f, 10f)
                        reflectiveQuadTo(19.16f, 9.54f)
                        reflectiveQuadTo(18.7f, 8.42f)
                        verticalLineTo(7.47f)
                        close()
                    }
                }
                .build()
        return _open_in_new!!
    }

private var _open_in_new: ImageVector? = null
