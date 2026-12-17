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
val delete_forever: ImageVector
    get() {
        if (_delete_forever != null) {
            return _delete_forever!!
        }
        _delete_forever =
            ImageVector.Builder(
                name = "delete_forever",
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
                        moveTo(6.73f, 21.85f)
                        quadToRelative(-1.33f, 0f, -2.24f, -0.91f)
                        quadTo(3.58f, 20.02f, 3.58f, 18.7f)
                        verticalLineTo(6.27f)
                        quadTo(2.93f, 6.27f, 2.46f, 5.81f)
                        reflectiveQuadTo(2f, 4.7f)
                        reflectiveQuadTo(2.46f, 3.59f)
                        reflectiveQuadTo(3.58f, 3.13f)
                        horizontalLineTo(8.43f)
                        quadToRelative(0f, -0.65f, 0.46f, -1.11f)
                        reflectiveQuadTo(10f, 1.55f)
                        horizontalLineToRelative(3.95f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        quadToRelative(0.46f, 0.46f, 0.46f, 1.11f)
                        horizontalLineToRelative(4.9f)
                        quadToRelative(0.65f, 0f, 1.11f, 0.46f)
                        reflectiveQuadTo(22f, 4.7f)
                        reflectiveQuadTo(21.54f, 5.81f)
                        quadTo(21.08f, 6.27f, 20.43f, 6.27f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        reflectiveQuadToRelative(-2.24f, 0.91f)
                        horizontalLineTo(6.73f)
                        close()
                        moveTo(12f, 14.33f)
                        lineToRelative(1.63f, 1.63f)
                        quadToRelative(0.38f, 0.38f, 0.91f, 0.36f)
                        reflectiveQuadToRelative(0.91f, -0.39f)
                        reflectiveQuadToRelative(0.38f, -0.91f)
                        reflectiveQuadTo(15.45f, 14.1f)
                        lineTo(13.83f, 12.5f)
                        lineToRelative(1.63f, -1.63f)
                        quadTo(15.83f, 10.5f, 15.83f, 9.96f)
                        reflectiveQuadTo(15.45f, 9.05f)
                        reflectiveQuadTo(14.54f, 8.67f)
                        reflectiveQuadTo(13.63f, 9.05f)
                        lineTo(12f, 10.68f)
                        lineTo(10.38f, 9.05f)
                        quadTo(10f, 8.67f, 9.48f, 8.67f)
                        reflectiveQuadTo(8.58f, 9.05f)
                        reflectiveQuadTo(8.2f, 9.96f)
                        reflectiveQuadToRelative(0.38f, 0.91f)
                        lineToRelative(1.6f, 1.63f)
                        lineTo(8.55f, 14.13f)
                        quadTo(8.18f, 14.5f, 8.19f, 15.03f)
                        reflectiveQuadToRelative(0.39f, 0.9f)
                        reflectiveQuadTo(9.49f, 16.3f)
                        reflectiveQuadTo(10.4f, 15.93f)
                        lineTo(12f, 14.33f)
                        close()
                    }
                }
                .build()
        return _delete_forever!!
    }

private var _delete_forever: ImageVector? = null
