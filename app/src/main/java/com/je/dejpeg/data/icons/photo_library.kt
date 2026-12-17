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
val photo_library: ImageVector
    get() {
        if (_photo_library != null) {
            return _photo_library!!
        }
        _photo_library =
            ImageVector.Builder(
                name = "photo_library",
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
                        moveTo(9.58f, 13.43f)
                        horizontalLineToRelative(10f)
                        lineTo(16.13f, 8.92f)
                        lineToRelative(-2.3f, 3f)
                        lineToRelative(-1.55f, -2f)
                        lineToRelative(-2.7f, 3.5f)
                        close()
                        moveToRelative(-0.7f, 4.85f)
                        quadToRelative(-1.32f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(5.73f, 15.13f)
                        verticalLineTo(3.72f)
                        quadTo(5.73f, 2.4f, 6.64f, 1.49f)
                        reflectiveQuadTo(8.88f, 0.57f)
                        horizontalLineToRelative(11.4f)
                        quadToRelative(1.32f, 0f, 2.24f, 0.91f)
                        reflectiveQuadToRelative(0.91f, 2.24f)
                        verticalLineToRelative(11.4f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(8.88f)
                        close()
                        moveToRelative(0f, -3.15f)
                        horizontalLineToRelative(11.4f)
                        verticalLineTo(3.72f)
                        horizontalLineTo(8.88f)
                        verticalLineToRelative(11.4f)
                        close()
                        moveToRelative(-5.15f, 8.3f)
                        quadToRelative(-1.32f, 0f, -2.24f, -0.91f)
                        quadTo(0.58f, 21.6f, 0.58f, 20.27f)
                        verticalLineTo(5.72f)
                        horizontalLineTo(3.73f)
                        verticalLineTo(20.27f)
                        horizontalLineTo(18.28f)
                        verticalLineToRelative(3.15f)
                        horizontalLineTo(3.73f)
                        close()
                        moveTo(8.88f, 3.72f)
                        horizontalLineToRelative(11.4f)
                        verticalLineToRelative(11.4f)
                        horizontalLineTo(8.88f)
                        verticalLineTo(3.72f)
                        close()
                    }
                }
                .build()
        return _photo_library!!
    }

private var _photo_library: ImageVector? = null
