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
val settings: ImageVector
    get() {
        if (_settings != null) {
            return _settings!!
        }
        _settings =
            ImageVector.Builder(
                name = "settings",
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
                        moveTo(10.35f, 22.85f)
                        quadToRelative(-0.8f, 0f, -1.38f, -0.51f)
                        quadTo(8.4f, 21.83f, 8.3f, 21.05f)
                        lineTo(8.08f, 19.38f)
                        quadTo(7.95f, 19.33f, 7.83f, 19.25f)
                        reflectiveQuadTo(7.58f, 19.1f)
                        lineTo(6.05f, 19.75f)
                        quadToRelative(-0.73f, 0.3f, -1.48f, 0.06f)
                        reflectiveQuadTo(3.43f, 18.88f)
                        lineTo(1.78f, 15.95f)
                        quadTo(1.38f, 15.28f, 1.54f, 14.51f)
                        reflectiveQuadTo(2.33f, 13.27f)
                        lineToRelative(1.3f, -1f)
                        quadToRelative(0f, -0.07f, 0f, -0.14f)
                        reflectiveQuadTo(3.63f, 12f)
                        reflectiveQuadToRelative(0f, -0.14f)
                        reflectiveQuadToRelative(0f, -0.14f)
                        lineTo(2.33f, 10.75f)
                        quadTo(1.68f, 10.27f, 1.53f, 9.51f)
                        reflectiveQuadTo(1.78f, 8.05f)
                        lineTo(3.43f, 5.15f)
                        quadTo(3.83f, 4.47f, 4.56f, 4.22f)
                        reflectiveQuadTo(6.03f, 4.27f)
                        lineToRelative(1.6f, 0.65f)
                        quadTo(7.75f, 4.85f, 7.85f, 4.79f)
                        reflectiveQuadTo(8.08f, 4.67f)
                        lineTo(8.3f, 2.97f)
                        quadTo(8.4f, 2.17f, 8.98f, 1.66f)
                        reflectiveQuadTo(10.35f, 1.15f)
                        horizontalLineToRelative(3.3f)
                        quadToRelative(0.8f, 0f, 1.38f, 0.51f)
                        reflectiveQuadTo(15.7f, 2.97f)
                        lineToRelative(0.22f, 1.7f)
                        quadToRelative(0.13f, 0.05f, 0.25f, 0.11f)
                        reflectiveQuadToRelative(0.25f, 0.14f)
                        lineTo(17.95f, 4.27f)
                        quadToRelative(0.73f, -0.3f, 1.48f, -0.05f)
                        reflectiveQuadToRelative(1.15f, 0.93f)
                        lineToRelative(1.65f, 2.9f)
                        quadToRelative(0.4f, 0.7f, 0.25f, 1.46f)
                        reflectiveQuadToRelative(-0.8f, 1.24f)
                        lineToRelative(-1.32f, 0.97f)
                        quadToRelative(0f, 0.07f, 0f, 0.14f)
                        reflectiveQuadToRelative(0f, 0.14f)
                        reflectiveQuadToRelative(-0.01f, 0.14f)
                        reflectiveQuadToRelative(-0.01f, 0.14f)
                        lineToRelative(1.32f, 0.98f)
                        quadToRelative(0.65f, 0.47f, 0.8f, 1.24f)
                        reflectiveQuadTo(22.2f, 15.95f)
                        lineToRelative(-1.68f, 2.93f)
                        quadToRelative(-0.4f, 0.68f, -1.14f, 0.93f)
                        reflectiveQuadTo(17.93f, 19.75f)
                        lineTo(16.38f, 19.1f)
                        quadToRelative(-0.13f, 0.07f, -0.22f, 0.15f)
                        reflectiveQuadToRelative(-0.23f, 0.13f)
                        lineTo(15.7f, 21.05f)
                        quadToRelative(-0.1f, 0.77f, -0.68f, 1.29f)
                        reflectiveQuadToRelative(-1.38f, 0.51f)
                        horizontalLineToRelative(-3.3f)
                        close()
                        moveTo(11.98f, 15.5f)
                        quadToRelative(1.45f, 0f, 2.47f, -1.03f)
                        reflectiveQuadTo(15.48f, 12f)
                        reflectiveQuadTo(14.45f, 9.52f)
                        reflectiveQuadTo(11.98f, 8.5f)
                        reflectiveQuadTo(9.5f, 9.52f)
                        reflectiveQuadTo(8.48f, 12f)
                        reflectiveQuadTo(9.5f, 14.48f)
                        reflectiveQuadToRelative(2.48f, 1.03f)
                        close()
                    }
                }
                .build()
        return _settings!!
    }

private var _settings: ImageVector? = null
