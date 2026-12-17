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
val save: ImageVector
    get() {
        if (_save != null) {
            return _save!!
        }
        _save =
            ImageVector.Builder(
                name = "save",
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
                        horizontalLineTo(16.05f)
                        quadToRelative(0.63f, 0f, 1.2f, 0.24f)
                        reflectiveQuadToRelative(1.03f, 0.69f)
                        lineToRelative(2.65f, 2.65f)
                        quadToRelative(0.45f, 0.45f, 0.69f, 1.03f)
                        reflectiveQuadToRelative(0.24f, 1.2f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(5.3f)
                        close()
                        moveToRelative(8.82f, -5.03f)
                        quadTo(15f, 15.95f, 15f, 14.7f)
                        reflectiveQuadTo(14.13f, 12.58f)
                        reflectiveQuadTo(12f, 11.7f)
                        reflectiveQuadTo(9.88f, 12.58f)
                        reflectiveQuadTo(9f, 14.7f)
                        reflectiveQuadToRelative(0.88f, 2.13f)
                        reflectiveQuadTo(12f, 17.7f)
                        reflectiveQuadToRelative(2.13f, -0.88f)
                        close()
                        moveTo(7.88f, 10.3f)
                        horizontalLineToRelative(5.85f)
                        quadToRelative(0.65f, 0f, 1.11f, -0.46f)
                        quadTo(15.3f, 9.38f, 15.3f, 8.73f)
                        verticalLineTo(7.88f)
                        quadToRelative(0f, -0.65f, -0.46f, -1.11f)
                        reflectiveQuadTo(13.73f, 6.3f)
                        horizontalLineTo(7.88f)
                        quadTo(7.23f, 6.3f, 6.76f, 6.76f)
                        reflectiveQuadTo(6.3f, 7.88f)
                        verticalLineTo(8.73f)
                        quadToRelative(0f, 0.65f, 0.46f, 1.11f)
                        reflectiveQuadTo(7.88f, 10.3f)
                        close()
                    }
                }
                .build()
        return _save!!
    }

private var _save: ImageVector? = null
