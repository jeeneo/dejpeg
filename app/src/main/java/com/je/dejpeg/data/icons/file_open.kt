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
val file_open: ImageVector
    get() {
        if (_file_open != null) {
            return _file_open!!
        }
        _file_open =
            ImageVector.Builder(
                name = "file_open",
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
                        moveTo(18f, 15.43f)
                        horizontalLineToRelative(4.18f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadTo(23.75f, 17f)
                        reflectiveQuadToRelative(-0.46f, 1.11f)
                        reflectiveQuadToRelative(-1.11f, 0.46f)
                        horizontalLineToRelative(-0.4f)
                        lineToRelative(1.27f, 1.28f)
                        quadToRelative(0.45f, 0.45f, 0.46f, 1.09f)
                        reflectiveQuadToRelative(-0.44f, 1.11f)
                        quadToRelative(-0.48f, 0.47f, -1.13f, 0.49f)
                        reflectiveQuadTo(20.83f, 22.08f)
                        lineTo(19.58f, 20.8f)
                        verticalLineToRelative(0.38f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        reflectiveQuadTo(18f, 22.75f)
                        reflectiveQuadTo(16.89f, 22.29f)
                        quadTo(16.43f, 21.83f, 16.43f, 21.18f)
                        verticalLineTo(17f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        quadTo(17.35f, 15.43f, 18f, 15.43f)
                        close()
                        moveTo(12.7f, 4.3f)
                        verticalLineTo(7.72f)
                        quadToRelative(0f, 0.65f, 0.46f, 1.11f)
                        reflectiveQuadTo(14.28f, 9.3f)
                        horizontalLineTo(17.7f)
                        lineToRelative(-5f, -5f)
                        close()
                        moveTo(6.3f, 1.15f)
                        horizontalLineToRelative(6.75f)
                        quadToRelative(0.63f, 0f, 1.2f, 0.24f)
                        reflectiveQuadToRelative(1.03f, 0.69f)
                        lineToRelative(4.65f, 4.65f)
                        quadToRelative(0.45f, 0.45f, 0.69f, 1.03f)
                        reflectiveQuadToRelative(0.24f, 1.2f)
                        verticalLineToRelative(2.9f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        quadToRelative(-0.46f, 0.46f, -1.11f, 0.46f)
                        horizontalLineTo(16f)
                        quadToRelative(-0.65f, 0f, -1.11f, 0.46f)
                        reflectiveQuadTo(14.43f, 15f)
                        verticalLineToRelative(6.27f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        reflectiveQuadToRelative(-1.11f, 0.46f)
                        horizontalLineTo(6.3f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        reflectiveQuadTo(3.15f, 19.7f)
                        verticalLineTo(4.3f)
                        quadToRelative(0f, -1.32f, 0.91f, -2.24f)
                        quadTo(4.98f, 1.15f, 6.3f, 1.15f)
                        close()
                    }
                }
                .build()
        return _file_open!!
    }

private var _file_open: ImageVector? = null
