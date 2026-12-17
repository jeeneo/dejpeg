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
val refresh: ImageVector
    get() {
        if (_refresh != null) {
            return _refresh!!
        }
        _refresh =
            ImageVector.Builder(
                name = "refresh",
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
                        moveTo(11.9f, 20.85f)
                        quadToRelative(-3.68f, 0f, -6.26f, -2.59f)
                        quadTo(3.05f, 15.68f, 3.05f, 12f)
                        quadToRelative(0f, -3.68f, 2.59f, -6.26f)
                        reflectiveQuadTo(11.9f, 3.15f)
                        quadToRelative(1.95f, 0f, 3.69f, 0.79f)
                        quadToRelative(1.74f, 0.79f, 2.96f, 2.29f)
                        verticalLineTo(4.35f)
                        quadToRelative(0f, -0.5f, 0.35f, -0.85f)
                        reflectiveQuadTo(19.75f, 3.15f)
                        reflectiveQuadTo(20.6f, 3.5f)
                        reflectiveQuadToRelative(0.35f, 0.85f)
                        verticalLineTo(9.8f)
                        quadToRelative(0f, 0.65f, -0.46f, 1.11f)
                        quadToRelative(-0.46f, 0.46f, -1.11f, 0.46f)
                        horizontalLineToRelative(-5.5f)
                        quadToRelative(-0.5f, 0f, -0.84f, -0.35f)
                        quadTo(12.7f, 10.68f, 12.7f, 10.17f)
                        reflectiveQuadTo(13.05f, 9.34f)
                        reflectiveQuadTo(13.9f, 9f)
                        horizontalLineToRelative(2.85f)
                        quadTo(15.95f, 7.75f, 14.68f, 7.02f)
                        reflectiveQuadTo(11.9f, 6.3f)
                        quadTo(9.53f, 6.3f, 7.86f, 7.96f)
                        quadTo(6.2f, 9.63f, 6.2f, 12f)
                        reflectiveQuadToRelative(1.66f, 4.04f)
                        reflectiveQuadTo(11.9f, 17.7f)
                        quadToRelative(1.43f, 0f, 2.65f, -0.68f)
                        reflectiveQuadToRelative(2.02f, -1.8f)
                        quadToRelative(0.35f, -0.5f, 0.96f, -0.7f)
                        reflectiveQuadToRelative(1.19f, 0.02f)
                        quadToRelative(0.6f, 0.23f, 0.88f, 0.78f)
                        quadToRelative(0.27f, 0.55f, -0.02f, 1.05f)
                        quadTo(18.4f, 18.4f, 16.36f, 19.63f)
                        reflectiveQuadTo(11.9f, 20.85f)
                        close()
                    }
                }
                .build()
        return _refresh!!
    }

private var _refresh: ImageVector? = null
