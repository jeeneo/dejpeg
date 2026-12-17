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
val save_as: ImageVector
    get() {
        if (_save_as != null) {
            return _save_as!!
        }
        _save_as =
            ImageVector.Builder(
                name = "save_as",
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
                        moveTo(6.3f, 10.3f)
                        horizontalLineToRelative(9f)
                        verticalLineToRelative(-4f)
                        horizontalLineToRelative(-9f)
                        verticalLineToRelative(4f)
                        close()
                        moveToRelative(-1f, 11.55f)
                        quadTo(4f, 21.85f, 3.08f, 20.93f)
                        reflectiveQuadTo(2.15f, 18.7f)
                        verticalLineTo(5.3f)
                        quadTo(2.15f, 4f, 3.08f, 3.07f)
                        reflectiveQuadTo(5.3f, 2.15f)
                        horizontalLineTo(16.05f)
                        quadToRelative(0.63f, 0f, 1.2f, 0.24f)
                        reflectiveQuadToRelative(1.03f, 0.69f)
                        lineToRelative(2.65f, 2.65f)
                        quadToRelative(0.45f, 0.45f, 0.69f, 1.03f)
                        reflectiveQuadToRelative(0.24f, 1.2f)
                        verticalLineToRelative(2.68f)
                        quadToRelative(0f, 0.63f, -0.51f, 1f)
                        reflectiveQuadToRelative(-1.16f, 0.25f)
                        quadTo(19.8f, 11.85f, 19.43f, 11.89f)
                        reflectiveQuadTo(18.7f, 12.05f)
                        quadToRelative(-0.42f, 0.13f, -0.82f, 0.36f)
                        quadTo(17.48f, 12.65f, 17.13f, 13f)
                        lineToRelative(-2.15f, 2.15f)
                        quadTo(15f, 15.03f, 15f, 14.93f)
                        quadToRelative(0f, -0.1f, 0f, -0.22f)
                        quadToRelative(0f, -1.25f, -0.88f, -2.13f)
                        reflectiveQuadTo(12f, 11.7f)
                        reflectiveQuadTo(9.88f, 12.58f)
                        reflectiveQuadTo(9f, 14.7f)
                        reflectiveQuadToRelative(0.88f, 2.13f)
                        reflectiveQuadTo(12f, 17.7f)
                        quadToRelative(0.13f, 0f, 0.21f, 0f)
                        reflectiveQuadToRelative(0.21f, -0.02f)
                        lineToRelative(-0.65f, 0.65f)
                        quadToRelative(-0.45f, 0.45f, -0.69f, 1.01f)
                        reflectiveQuadToRelative(-0.24f, 1.21f)
                        quadToRelative(0f, 0.55f, -0.38f, 0.93f)
                        reflectiveQuadTo(9.55f, 21.85f)
                        horizontalLineTo(5.3f)
                        close()
                        moveToRelative(7.55f, 0.42f)
                        verticalLineTo(20.73f)
                        quadToRelative(0f, -0.33f, 0.13f, -0.6f)
                        reflectiveQuadToRelative(0.35f, -0.5f)
                        lineToRelative(5.2f, -5.2f)
                        quadToRelative(0.3f, -0.3f, 0.66f, -0.44f)
                        reflectiveQuadToRelative(0.74f, -0.14f)
                        quadToRelative(0.4f, 0f, 0.76f, 0.15f)
                        reflectiveQuadToRelative(0.66f, 0.45f)
                        lineToRelative(0.93f, 0.93f)
                        quadToRelative(0.27f, 0.3f, 0.43f, 0.66f)
                        reflectiveQuadToRelative(0.15f, 0.74f)
                        quadToRelative(0f, 0.4f, -0.14f, 0.76f)
                        reflectiveQuadTo(22.28f, 18.2f)
                        lineToRelative(-5.2f, 5.2f)
                        quadToRelative(-0.22f, 0.23f, -0.5f, 0.34f)
                        reflectiveQuadToRelative(-0.6f, 0.11f)
                        horizontalLineTo(14.43f)
                        quadToRelative(-0.65f, 0f, -1.11f, -0.46f)
                        quadTo(12.85f, 22.93f, 12.85f, 22.28f)
                        close()
                        moveTo(20.18f, 17.5f)
                        lineToRelative(0.68f, -0.73f)
                        lineTo(19.93f, 15.85f)
                        lineToRelative(-0.7f, 0.7f)
                        lineToRelative(0.95f, 0.95f)
                        close()
                    }
                }
                .build()
        return _save_as!!
    }

private var _save_as: ImageVector? = null
