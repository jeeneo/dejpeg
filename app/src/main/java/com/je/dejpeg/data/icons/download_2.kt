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
val download_2: ImageVector
    get() {
        if (_download_2 != null) {
            return _download_2!!
        }
        _download_2 =
            ImageVector.Builder(
                name = "download_2",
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
                        moveTo(4.73f, 19.7f)
                        horizontalLineTo(19.28f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadToRelative(0.46f, 1.11f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        reflectiveQuadToRelative(-1.11f, 0.46f)
                        horizontalLineTo(4.73f)
                        quadToRelative(-0.65f, 0f, -1.11f, -0.46f)
                        quadTo(3.15f, 21.93f, 3.15f, 21.28f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        reflectiveQuadTo(4.73f, 19.7f)
                        close()
                        moveToRelative(6.61f, -3.09f)
                        quadTo(11.03f, 16.48f, 10.78f, 16.18f)
                        lineTo(5.2f, 9.2f)
                        quadTo(4.58f, 8.42f, 5f, 7.54f)
                        reflectiveQuadTo(6.43f, 6.65f)
                        horizontalLineTo(7.85f)
                        verticalLineTo(2.72f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        quadTo(8.78f, 1.15f, 9.43f, 1.15f)
                        horizontalLineToRelative(5.15f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadToRelative(0.46f, 1.11f)
                        verticalLineTo(6.65f)
                        horizontalLineToRelative(1.42f)
                        quadToRelative(1f, 0f, 1.43f, 0.89f)
                        reflectiveQuadTo(18.8f, 9.2f)
                        lineToRelative(-5.57f, 6.98f)
                        quadToRelative(-0.25f, 0.3f, -0.56f, 0.44f)
                        reflectiveQuadTo(12f, 16.75f)
                        reflectiveQuadTo(11.34f, 16.61f)
                        close()
                    }
                }
                .build()
        return _download_2!!
    }

private var _download_2: ImageVector? = null
