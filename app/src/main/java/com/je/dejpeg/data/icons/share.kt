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
val share: ImageVector
    get() {
        if (_share != null) {
            return _share!!
        }
        _share =
            ImageVector.Builder(
                name = "share",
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
                        moveTo(17.1f, 22.85f)
                        quadToRelative(-1.57f, 0f, -2.67f, -1.09f)
                        reflectiveQuadTo(13.33f, 19.1f)
                        quadToRelative(0f, -0.13f, 0.05f, -0.48f)
                        lineTo(7.2f, 15.05f)
                        quadTo(6.73f, 15.4f, 6.15f, 15.6f)
                        reflectiveQuadTo(4.93f, 15.8f)
                        quadToRelative(-1.57f, 0f, -2.67f, -1.11f)
                        reflectiveQuadTo(1.15f, 12.01f)
                        reflectiveQuadTo(2.25f, 9.31f)
                        reflectiveQuadTo(4.93f, 8.2f)
                        quadToRelative(0.65f, 0f, 1.25f, 0.21f)
                        reflectiveQuadTo(7.28f, 9f)
                        lineTo(13.35f, 5.47f)
                        quadTo(13.33f, 5.35f, 13.33f, 5.2f)
                        reflectiveQuadToRelative(0f, -0.27f)
                        quadToRelative(0f, -1.57f, 1.1f, -2.67f)
                        reflectiveQuadTo(17.1f, 1.15f)
                        quadToRelative(1.57f, 0f, 2.67f, 1.1f)
                        reflectiveQuadToRelative(1.1f, 2.68f)
                        reflectiveQuadTo(19.77f, 7.6f)
                        reflectiveQuadTo(17.1f, 8.7f)
                        quadToRelative(-0.71f, 0f, -1.33f, -0.24f)
                        quadTo(15.15f, 8.23f, 14.65f, 7.8f)
                        lineTo(8.68f, 11.23f)
                        quadToRelative(0.05f, 0.2f, 0.06f, 0.39f)
                        reflectiveQuadToRelative(0.01f, 0.4f)
                        reflectiveQuadTo(8.73f, 12.44f)
                        reflectiveQuadTo(8.65f, 12.85f)
                        lineToRelative(5.95f, 3.42f)
                        quadToRelative(0.5f, -0.45f, 1.14f, -0.71f)
                        reflectiveQuadTo(17.1f, 15.3f)
                        quadToRelative(1.57f, 0f, 2.67f, 1.11f)
                        reflectiveQuadToRelative(1.1f, 2.69f)
                        reflectiveQuadToRelative(-1.1f, 2.67f)
                        reflectiveQuadTo(17.1f, 22.85f)
                        close()
                    }
                }
                .build()
        return _share!!
    }

private var _share: ImageVector? = null
