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
val add_photo_alternate: ImageVector
    get() {
        if (_add_photo_alternate != null) {
            return _add_photo_alternate!!
        }
        _add_photo_alternate =
            ImageVector.Builder(
                name = "add_photo_alternate",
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
                        horizontalLineToRelative(6.55f)
                        quadToRelative(0.74f, 0f, 1.13f, 0.66f)
                        quadTo(13.38f, 3.47f, 13.1f, 4.2f)
                        quadTo(13f, 4.55f, 12.96f, 4.9f)
                        reflectiveQuadTo(12.93f, 5.6f)
                        quadToRelative(0f, 2.27f, 1.59f, 3.87f)
                        reflectiveQuadToRelative(3.86f, 1.6f)
                        quadToRelative(0.35f, 0f, 0.71f, -0.04f)
                        reflectiveQuadTo(19.8f, 10.9f)
                        quadToRelative(0.78f, -0.2f, 1.41f, 0.16f)
                        reflectiveQuadToRelative(0.64f, 1.09f)
                        verticalLineTo(18.7f)
                        quadToRelative(0f, 1.32f, -0.91f, 2.24f)
                        quadToRelative(-0.91f, 0.91f, -2.24f, 0.91f)
                        horizontalLineTo(5.3f)
                        close()
                        moveTo(6f, 17f)
                        horizontalLineTo(18f)
                        lineTo(14.25f, 12f)
                        lineToRelative(-3f, 4f)
                        lineTo(9f, 13f)
                        lineTo(6f, 17f)
                        close()
                        moveTo(17.55f, 8.73f)
                        quadTo(17.2f, 8.39f, 17.2f, 7.88f)
                        verticalLineTo(6.8f)
                        horizontalLineTo(16.1f)
                        quadToRelative(-0.5f, 0f, -0.84f, -0.35f)
                        reflectiveQuadTo(14.93f, 5.6f)
                        reflectiveQuadTo(15.27f, 4.76f)
                        quadTo(15.61f, 4.42f, 16.13f, 4.42f)
                        horizontalLineTo(17.2f)
                        verticalLineTo(3.32f)
                        quadToRelative(0f, -0.5f, 0.35f, -0.84f)
                        reflectiveQuadTo(18.4f, 2.15f)
                        reflectiveQuadToRelative(0.84f, 0.34f)
                        quadToRelative(0.34f, 0.34f, 0.34f, 0.84f)
                        verticalLineToRelative(1.1f)
                        horizontalLineToRelative(1.1f)
                        quadToRelative(0.5f, 0f, 0.84f, 0.34f)
                        reflectiveQuadTo(21.85f, 5.6f)
                        reflectiveQuadTo(21.51f, 6.45f)
                        reflectiveQuadTo(20.68f, 6.8f)
                        horizontalLineToRelative(-1.1f)
                        verticalLineTo(7.9f)
                        quadToRelative(0f, 0.5f, -0.34f, 0.84f)
                        reflectiveQuadTo(18.4f, 9.07f)
                        reflectiveQuadTo(17.55f, 8.73f)
                        close()
                    }
                }
                .build()
        return _add_photo_alternate!!
    }

private var _add_photo_alternate: ImageVector? = null
