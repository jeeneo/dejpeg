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
val camera: ImageVector
    get() {
        if (_camera != null) {
            return _camera!!
        }
        _camera =
            ImageVector.Builder(
                name = "camera",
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
                        moveTo(12.83f, 8f)
                        quadTo(12.35f, 8f, 12.11f, 7.6f)
                        reflectiveQuadTo(12.13f, 6.8f)
                        lineTo(14.58f, 2.55f)
                        quadTo(14.83f, 2.13f, 15.29f, 1.96f)
                        reflectiveQuadTo(16.18f, 2f)
                        quadToRelative(1.68f, 0.7f, 3.01f, 1.9f)
                        reflectiveQuadTo(21.4f, 6.68f)
                        quadTo(21.7f, 7.2f, 21.46f, 7.6f)
                        reflectiveQuadTo(20.58f, 8f)
                        horizontalLineTo(12.83f)
                        close()
                        moveTo(7.58f, 9.38f)
                        lineTo(5.08f, 5.1f)
                        quadTo(4.83f, 4.67f, 4.93f, 4.2f)
                        quadTo(5.03f, 3.72f, 5.38f, 3.45f)
                        quadTo(6.65f, 2.5f, 8.16f, 1.89f)
                        quadTo(9.68f, 1.27f, 11.38f, 1.17f)
                        quadToRelative(0.2f, -0.02f, 0.41f, -0.01f)
                        reflectiveQuadTo(12.2f, 1.17f)
                        quadToRelative(0.63f, 0f, 0.85f, 0.44f)
                        reflectiveQuadTo(12.95f, 2.6f)
                        lineToRelative(-4f, 6.78f)
                        quadTo(8.7f, 9.77f, 8.26f, 9.77f)
                        reflectiveQuadTo(7.58f, 9.38f)
                        close()
                        moveToRelative(-5.03f, 5.2f)
                        quadToRelative(-0.45f, 0f, -0.84f, -0.31f)
                        reflectiveQuadTo(1.25f, 13.52f)
                        quadTo(1.2f, 13.18f, 1.18f, 12.8f)
                        reflectiveQuadTo(1.15f, 12f)
                        quadToRelative(0f, -1.5f, 0.4f, -2.88f)
                        reflectiveQuadTo(2.68f, 6.52f)
                        quadTo(3f, 5.97f, 3.5f, 5.99f)
                        reflectiveQuadTo(4.33f, 6.57f)
                        lineToRelative(3.93f, 6.8f)
                        quadToRelative(0.25f, 0.4f, 0.01f, 0.8f)
                        reflectiveQuadToRelative(-0.71f, 0.4f)
                        horizontalLineToRelative(-5f)
                        close()
                        moveTo(7.85f, 22f)
                        quadTo(6.2f, 21.3f, 4.84f, 20.1f)
                        reflectiveQuadTo(2.6f, 17.33f)
                        quadTo(2.3f, 16.8f, 2.55f, 16.4f)
                        reflectiveQuadTo(3.45f, 16f)
                        horizontalLineToRelative(7.73f)
                        quadToRelative(0.47f, 0f, 0.7f, 0.4f)
                        reflectiveQuadToRelative(-0.02f, 0.8f)
                        lineToRelative(-2.4f, 4.23f)
                        quadTo(9.2f, 21.85f, 8.74f, 22.03f)
                        reflectiveQuadTo(7.85f, 22f)
                        close()
                        moveToRelative(4.65f, 0.82f)
                        quadToRelative(-0.15f, 0f, -0.32f, 0f)
                        reflectiveQuadToRelative(-0.35f, 0f)
                        quadToRelative(-0.63f, 0f, -0.85f, -0.43f)
                        reflectiveQuadToRelative(0.1f, -0.97f)
                        lineTo(15f, 14.65f)
                        quadToRelative(0.25f, -0.4f, 0.71f, -0.4f)
                        reflectiveQuadToRelative(0.71f, 0.4f)
                        lineToRelative(2.45f, 4.25f)
                        quadToRelative(0.25f, 0.43f, 0.16f, 0.91f)
                        reflectiveQuadTo(18.58f, 20.6f)
                        quadToRelative(-1.27f, 0.97f, -2.81f, 1.55f)
                        reflectiveQuadTo(12.5f, 22.83f)
                        close()
                        moveToRelative(7.2f, -5.4f)
                        lineToRelative(-3.95f, -6.8f)
                        quadTo(15.5f, 10.23f, 15.74f, 9.82f)
                        reflectiveQuadToRelative(0.71f, -0.4f)
                        horizontalLineToRelative(5f)
                        quadToRelative(0.45f, 0f, 0.82f, 0.31f)
                        reflectiveQuadToRelative(0.45f, 0.74f)
                        quadToRelative(0.05f, 0.35f, 0.09f, 0.72f)
                        reflectiveQuadTo(22.85f, 12f)
                        quadToRelative(0f, 1.47f, -0.39f, 2.86f)
                        reflectiveQuadToRelative(-1.14f, 2.61f)
                        quadToRelative(-0.3f, 0.52f, -0.8f, 0.51f)
                        reflectiveQuadTo(19.7f, 17.43f)
                        close()
                    }
                }
                .build()
        return _camera!!
    }

private var _camera: ImageVector? = null
