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
val gradient: ImageVector
    get() {
        if (_gradient != null) {
            return _gradient!!
        }
        _gradient =
            ImageVector.Builder(
                name = "gradient",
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
                        quadTo(4f, 21.85f, 3.08f, 20.93f)
                        reflectiveQuadTo(2.15f, 18.7f)
                        verticalLineTo(5.27f)
                        quadToRelative(0f, -1.3f, 0.93f, -2.21f)
                        reflectiveQuadTo(5.3f, 2.15f)
                        horizontalLineTo(18.73f)
                        quadToRelative(1.3f, 0f, 2.21f, 0.91f)
                        quadToRelative(0.91f, 0.91f, 0.91f, 2.21f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.3f, -0.91f, 2.23f)
                        quadToRelative(-0.91f, 0.93f, -2.21f, 0.93f)
                        horizontalLineTo(5.3f)
                        close()
                        moveTo(11.05f, 11f)
                        verticalLineToRelative(1.92f)
                        horizontalLineToRelative(1.9f)
                        verticalLineTo(11f)
                        horizontalLineToRelative(-1.9f)
                        close()
                        moveTo(7.2f, 11f)
                        verticalLineToRelative(1.92f)
                        horizontalLineTo(9.13f)
                        verticalLineTo(11f)
                        horizontalLineTo(7.2f)
                        close()
                        moveToRelative(1.92f, 1.92f)
                        verticalLineToRelative(1.93f)
                        horizontalLineToRelative(1.93f)
                        verticalLineTo(12.93f)
                        horizontalLineTo(9.13f)
                        close()
                        moveToRelative(3.83f, 0f)
                        verticalLineToRelative(1.93f)
                        horizontalLineToRelative(1.92f)
                        verticalLineTo(12.93f)
                        horizontalLineTo(12.95f)
                        close()
                        moveToRelative(-7.65f, 0f)
                        verticalLineToRelative(1.93f)
                        horizontalLineTo(7.2f)
                        verticalLineTo(12.93f)
                        horizontalLineTo(5.3f)
                        close()
                        moveTo(14.88f, 11f)
                        verticalLineToRelative(1.92f)
                        horizontalLineToRelative(1.91f)
                        verticalLineToRelative(1.93f)
                        horizontalLineTo(18.7f)
                        verticalLineTo(12.93f)
                        horizontalLineTo(16.79f)
                        verticalLineTo(11f)
                        horizontalLineTo(14.88f)
                        close()
                        moveTo(7.2f, 14.85f)
                        verticalLineToRelative(1.92f)
                        horizontalLineTo(5.3f)
                        verticalLineTo(18.7f)
                        horizontalLineTo(7.21f)
                        verticalLineTo(16.77f)
                        horizontalLineTo(9.13f)
                        verticalLineTo(18.7f)
                        horizontalLineToRelative(1.91f)
                        verticalLineTo(16.77f)
                        horizontalLineToRelative(1.91f)
                        verticalLineTo(18.7f)
                        horizontalLineToRelative(1.92f)
                        verticalLineTo(16.77f)
                        horizontalLineTo(16.8f)
                        verticalLineTo(18.7f)
                        horizontalLineToRelative(1.9f)
                        verticalLineTo(16.77f)
                        horizontalLineTo(16.79f)
                        verticalLineTo(14.85f)
                        horizontalLineTo(14.88f)
                        verticalLineToRelative(1.92f)
                        horizontalLineTo(12.96f)
                        verticalLineTo(14.85f)
                        horizontalLineTo(11.05f)
                        verticalLineToRelative(1.92f)
                        horizontalLineTo(9.13f)
                        verticalLineTo(14.85f)
                        horizontalLineTo(7.2f)
                        close()
                        moveTo(18.7f, 11f)
                        verticalLineToRelative(1.92f)
                        verticalLineTo(11f)
                        close()
                        moveToRelative(0f, 3.85f)
                        verticalLineToRelative(1.92f)
                        verticalLineTo(14.85f)
                        close()
                    }
                }
                .build()
        return _gradient!!
    }

private var _gradient: ImageVector? = null
